package service;

import model.Parking;
import model.Place;
import model.Reservation;
import model.Tarif;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {

    // Recherche un chevauchement avec une réservation confirmée.
    public boolean verifierChevauchement(Long placeId,
                                         LocalDateTime debut,
                                         LocalDateTime fin) throws SQLException {
        if (placeId == null || debut == null || fin == null || !debut.isBefore(fin)) {
            throw new IllegalArgumentException("Place ou créneau invalide.");
        }

        String sql = "SELECT COUNT(*) FROM reservation "
                + "WHERE place_id = ? AND statut = ? "
                + "AND date_debut < ? AND date_fin > ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, placeId);
            ps.setString(2, Reservation.CONFIRMEE);
            ps.setTimestamp(3, Timestamp.valueOf(fin));
            ps.setTimestamp(4, Timestamp.valueOf(debut));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Crée et confirme une réservation. L'identifiant est généré par la base.
    public Reservation reserver(Long conducteurId, Long placeId,
                                LocalDateTime debut, LocalDateTime fin)
            throws SQLException {

        if (conducteurId == null || placeId == null
                || debut == null || fin == null || !debut.isBefore(fin)) {
            throw new IllegalArgumentException("Informations de réservation incomplètes.");
        }

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Vérifier la place, le parking et le tarif associé.
                String sqlPlace = "SELECT pl.statut_physique, pl.est_reservable, "
                        + "pl.parking_id, pa.statut AS parking_statut "
                        + "FROM place pl JOIN parking pa ON pa.id = pl.parking_id "
                        + "WHERE pl.id = ?";

                Long parkingId;
                try (PreparedStatement ps = c.prepareStatement(sqlPlace)) {
                    ps.setLong(1, placeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Place introuvable.");

                        if (!Parking.PUBLIE.equals(rs.getString("parking_statut"))) {
                            throw new IllegalStateException("Ce parking n'est pas publié.");
                        }
                        if (!rs.getBoolean("est_reservable")
                                || !Place.LIBRE.equals(rs.getString("statut_physique"))) {
                            throw new IllegalStateException(
                                    "Cette place n'est pas réservable actuellement.");
                        }
                        parkingId = rs.getLong("parking_id");
                    }
                }

                // Vérifier les chevauchements dans la même transaction.
                String sqlChevauchement = "SELECT COUNT(*) FROM reservation "
                        + "WHERE place_id = ? AND statut = ? "
                        + "AND date_debut < ? AND date_fin > ?";
                try (PreparedStatement ps = c.prepareStatement(sqlChevauchement)) {
                    ps.setLong(1, placeId);
                    ps.setString(2, Reservation.CONFIRMEE);
                    ps.setTimestamp(3, Timestamp.valueOf(fin));
                    ps.setTimestamp(4, Timestamp.valueOf(debut));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException(
                                    "Cette place est déjà réservée pendant ce créneau.");
                        }
                    }
                }

                // Prendre le premier tarif configuré pour ce parking.
                Tarif tarif;
                String sqlTarif = "SELECT id, type_tarif, montant, unite, parking_id "
                        + "FROM tarif WHERE parking_id = ? ORDER BY id";
                try (PreparedStatement ps = c.prepareStatement(sqlTarif)) {
                    ps.setLong(1, parkingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Aucun tarif n'est configuré pour ce parking.");
                        }
                        tarif = new Tarif(
                                rs.getLong("id"),
                                rs.getString("type_tarif"),
                                rs.getDouble("montant"),
                                rs.getString("unite"),
                                rs.getLong("parking_id")
                        );
                    }
                }

                double montant = tarif.calculerMontantEstime(debut, fin);
                Reservation reservation = new Reservation(null, debut, fin, montant);

                String insert = "INSERT INTO reservation "
                        + "(date_debut, date_fin, statut, montant, conducteur_id, place_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = c.prepareStatement(
                        insert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setTimestamp(1, Timestamp.valueOf(debut));
                    ps.setTimestamp(2, Timestamp.valueOf(fin));
                    ps.setString(3, Reservation.CONFIRMEE);
                    ps.setDouble(4, montant);
                    ps.setLong(5, conducteurId);
                    ps.setLong(6, placeId);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("La base n'a pas retourné l'identifiant créé.");
                        }
                        reservation.setId(keys.getLong(1));
                    }
                }

                reservation.confirmer();
                c.commit();
                return reservation;

            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    // Réservations d'un conducteur connecté.
    public List<Reservation> listerReservationsConducteur(Long conducteurId)
            throws SQLException {
        if (conducteurId == null) throw new IllegalArgumentException("Conducteur obligatoire.");

        String sql = "SELECT id, date_debut, date_fin, statut, montant "
                + "FROM reservation WHERE conducteur_id = ? ORDER BY date_debut DESC";
        List<Reservation> liste = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, conducteurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lireReservation(rs));
                }
            }
        }
        return liste;
    }

    // Annulation limitée au propriétaire de la réservation.
    public void annulerReservation(Long reservationId, Long conducteurId)
            throws SQLException {
        if (reservationId == null || conducteurId == null) {
            throw new IllegalArgumentException("Réservation et conducteur obligatoires.");
        }

        String sql = "UPDATE reservation SET statut = ? "
                + "WHERE id = ? AND conducteur_id = ? AND statut = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Reservation.ANNULEE);
            ps.setLong(2, reservationId);
            ps.setLong(3, conducteurId);
            ps.setString(4, Reservation.CONFIRMEE);

            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException(
                        "Annulation impossible : réservation introuvable, déjà annulée "
                                + "ou ne vous appartenant pas.");
            }
        }
    }

    // Liste des réservations des parkings d'un gestionnaire.
    public List<ReservationGestionnaireItem> listerReservationsGestionnaire(
            Long gestionnaireId) throws SQLException {
        if (gestionnaireId == null) throw new IllegalArgumentException("Gestionnaire obligatoire.");

        String sql = "SELECT r.id, r.date_debut, r.date_fin, r.statut, r.montant, "
                + "p.nom AS nom_parking, pl.numero AS numero_place "
                + "FROM reservation r "
                + "JOIN place pl ON pl.id = r.place_id "
                + "JOIN parking p ON p.id = pl.parking_id "
                + "WHERE p.gestionnaire_id = ? "
                + "ORDER BY r.date_debut DESC";

        List<ReservationGestionnaireItem> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, gestionnaireId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation reservation = new Reservation(
                            rs.getLong("id"),
                            rs.getTimestamp("date_debut").toLocalDateTime(),
                            rs.getTimestamp("date_fin").toLocalDateTime(),
                            rs.getString("statut"),
                            rs.getDouble("montant")
                    );
                    liste.add(new ReservationGestionnaireItem(
                            rs.getString("nom_parking"),
                            rs.getInt("numero_place"),
                            reservation
                    ));
                }
            }
        }
        return liste;
    }

    private Reservation lireReservation(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getLong("id"),
                rs.getTimestamp("date_debut").toLocalDateTime(),
                rs.getTimestamp("date_fin").toLocalDateTime(),
                rs.getString("statut"),
                rs.getDouble("montant")
        );
    }

    public static class ReservationGestionnaireItem {
        private final String nomParking;
        private final int numeroPlace;
        private final Reservation reservation;

        public ReservationGestionnaireItem(String nomParking, int numeroPlace,
                                           Reservation reservation) {
            this.nomParking = nomParking;
            this.numeroPlace = numeroPlace;
            this.reservation = reservation;
        }

        public String getNomParking() { return nomParking; }
        public int getNumeroPlace() { return numeroPlace; }
        public Reservation getReservation() { return reservation; }
    }
}

