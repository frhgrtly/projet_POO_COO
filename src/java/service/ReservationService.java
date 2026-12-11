package service;

import model.Reservation;
import model.Reservable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {

    private final Connection connexion;

    // Constructeur
    public ReservationService(Connection connexion) {
        if (connexion == null) {
            throw new IllegalArgumentException("La connexion à la base de données est obligatoire.");
        }
        this.connexion = connexion;
    }

    // 1. Vérifier les chevauchements
    public boolean verifierChevauchement(Long placeId, LocalDateTime dateDebut, LocalDateTime dateFin) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM RESERVATION
                WHERE place_id = ?
                AND statut = 'CONFIRMEE'
                AND date_debut < ?
                AND date_fin > ?
                """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, placeId);
            ps.setTimestamp(2, Timestamp.valueOf(dateFin));
            ps.setTimestamp(3, Timestamp.valueOf(dateDebut));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // 2. Effectuer une réservation
    public boolean reserver(Reservation reservation, Long conducteurId, Long placeId, Reservable place) throws SQLException {

        if (reservation == null || place == null || conducteurId == null || placeId == null) {
            throw new IllegalArgumentException("Les informations de réservation sont obligatoires.");
        }

        if (reservation.getId() == null) {
            throw new IllegalArgumentException("L'identifiant de réservation est obligatoire.");
        }

        // Vérifier les dates
        LocalDateTime debut = reservation.getDateDebut();
        LocalDateTime fin = reservation.getDateFin();

        if (debut == null || fin == null || !debut.isBefore(fin)) {
            return false;
        }

        // Vérifier la disponibilité physique de la place
        if (!place.verifierDisponibilite(debut, fin)) {
            return false;
        }

        boolean ancienAutoCommit = connexion.getAutoCommit();

        try {
            connexion.setAutoCommit(false);

            // Vérifier les chevauchements dans la base
            if (verifierChevauchement(placeId, debut, fin)) {
                connexion.rollback();
                return false;
            }

            // Préparer l'enregistrement
            String sql = """
                    INSERT INTO RESERVATION
                    (id, date_debut, date_fin, statut,
                     montant, conducteur_id, place_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

            try (PreparedStatement ps = connexion.prepareStatement(sql)) {
                ps.setLong(1, reservation.getId());
                ps.setTimestamp(2, Timestamp.valueOf(debut));
                ps.setTimestamp(3, Timestamp.valueOf(fin));
                ps.setString(4, Reservation.CONFIRMEE);
                ps.setDouble(5, reservation.getMontantEstime());
                ps.setLong(6, conducteurId);
                ps.setLong(7, placeId);
                ps.executeUpdate();
            }
            // Confirmer la réservation dans l'objet Java
            reservation.confirmer();
            // Valider la transaction
            connexion.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            connexion.rollback();
            throw e;
        } finally {
            connexion.setAutoCommit(ancienAutoCommit);
        }
    }

    // 3. Annuler une réservation
    public boolean annulerReservation(Reservation reservation, Reservable place) throws SQLException {

        if (reservation == null || place == null) {
            return false;
        }

        if (!Reservation.CONFIRMEE.equals(reservation.getStatut())) {
            return false;
        }

        String sql = """
                UPDATE RESERVATION
                SET statut = 'ANNULEE'
                WHERE id = ?
                AND statut = 'CONFIRMEE'
                """;

        boolean ancienAutoCommit = connexion.getAutoCommit();

        try {
            connexion.setAutoCommit(false);
            try (PreparedStatement ps = connexion.prepareStatement(sql)) {
                ps.setLong(1, reservation.getId());
                int lignesModifiees = ps.executeUpdate();
                if (lignesModifiees == 0) {
                    connexion.rollback();
                    return false;
                }
            }
            reservation.annuler();

            if (!place.annulerReservation(reservation)) {
                connexion.rollback();
                return false;
            }
            connexion.commit();
            return true;

        } catch (SQLException | RuntimeException e) {
            connexion.rollback();
            throw e;
        } finally {
            connexion.setAutoCommit(ancienAutoCommit);
        }
    }

    // 4. Consulter les réservations d'un conducteur
    public List<Reservation> consulterReservations(Long conducteurId) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT id, date_debut, date_fin, statut, montant
                FROM RESERVATION
                WHERE conducteur_id = ?
                ORDER BY date_debut DESC
                """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, conducteurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation reservation = new Reservation(
                            rs.getLong("id"),
                            rs.getTimestamp("date_debut").toLocalDateTime(),
                            rs.getTimestamp("date_fin").toLocalDateTime(),
                            rs.getDouble("montant")
                    );

                    // Restaurer le statut enregistré
                    String statut = rs.getString("statut");

                    if (Reservation.CONFIRMEE.equals(statut)) {
                        reservation.confirmer();
                    } else if (Reservation.ANNULEE.equals(statut)) {
                        reservation.annuler();
                    }
                    reservations.add(reservation);
                }
            }
        }
        return reservations;
    }

    // 5. Consulter les réservations d'une place
    public List<Reservation> consulterReservationsPlace(Long placeId) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = """
                SELECT id, date_debut, date_fin, statut, montant
                FROM RESERVATION
                WHERE place_id = ?
                ORDER BY date_debut
                """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, placeId);
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Reservation reservation = new Reservation(
                            rs.getLong("id"),
                            rs.getTimestamp("date_debut").toLocalDateTime(),
                            rs.getTimestamp("date_fin").toLocalDateTime(),
                            rs.getDouble("montant")
                    );
                    String statut = rs.getString("statut");

                    if (Reservation.CONFIRMEE.equals(statut)) {
                        reservation.confirmer();
                    } else if (Reservation.ANNULEE.equals(statut)) {
                        reservation.annuler();
                    }
                    reservations.add(reservation);
                }
            }
        }
        return reservations;
    }
}