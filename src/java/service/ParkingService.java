package service;

import model.Parking;
import model.Place;
import model.Tarif;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès base de données pour les parkings, places et tarifs.
 * Chaque méthode reçoit l'id du gestionnaire connecté et vérifie dans la requête SQL
 * qu'il agit uniquement sur SES parkings (RG01).
 */
public class ParkingService {

    private static final String ACCES_PARKING = "Accès refusé : ce parking n'est pas associé à ce gestionnaire.";
    private static final String ACCES_PLACE = "Accès refusé : cette place n'appartient pas à l'un de vos parkings.";
    private static final String ACCES_TARIF = "Accès refusé : ce tarif n'appartient pas à l'un de vos parkings.";

    @FunctionalInterface
    private interface Travail<T> {
        T executer(Connection c) throws SQLException;
    }

    /** Exécute le travail dans une transaction (commit si OK, rollback sinon). */
    private <T> T transaction(Travail<T> travail) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                T resultat = travail.executer(c);
                c.commit();
                return resultat;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------------ Parkings

    public List<Parking> listerParkings(Long gestionnaireId) throws SQLException {
        return transaction(c -> {
            List<Parking> liste = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT * FROM parking WHERE gestionnaire_id = ? ORDER BY nom")) {
                ps.setLong(1, gestionnaireId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(versParking(rs));
                    }
                }
            }
            return liste;
        });
    }

    /** Crée une fiche : elle reste EN_ATTENTE_VALIDATION tant que l'administrateur ne l'a pas validée (RG02/RG05). */
    public Parking creerParking(Long gestionnaireId, String nom, String type, String adresse,
                                String ville, String quartier, String horaires) throws SQLException {
        Parking.verifierInformations(nom, type, adresse, ville, horaires);
        return transaction(c -> {
            long id;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO parking (nom, type, adresse, ville, quartier, horaires, statut, gestionnaire_id) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nom.trim());
                ps.setString(2, type);
                ps.setString(3, adresse.trim());
                ps.setString(4, ville.trim());
                ps.setString(5, vide(quartier));
                ps.setString(6, horaires.trim());
                ps.setString(7, Parking.EN_ATTENTE_VALIDATION);
                ps.setLong(8, gestionnaireId);
                ps.executeUpdate();
                try (ResultSet cles = ps.getGeneratedKeys()) {
                    cles.next();
                    id = cles.getLong(1);
                }
            }
            // Notification interne pour les administrateurs (BF09)
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO notification (message, utilisateur_id) "
                            + "SELECT ?, id FROM utilisateur WHERE role = 'ADMINISTRATEUR'")) {
                ps.setString(1, "Nouvelle fiche de parking en attente de validation : " + nom.trim());
                ps.executeUpdate();
            }
            return new Parking(id, nom.trim(), type, adresse.trim(), ville.trim(), vide(quartier),
                    horaires.trim(), Parking.EN_ATTENTE_VALIDATION, gestionnaireId);
        });
    }

    public void modifierParking(Long gestionnaireId, Parking p) throws SQLException {
        Parking.verifierInformations(p.getNom(), p.getType(), p.getAdresse(), p.getVille(), p.getHoraires());
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE parking SET nom = ?, type = ?, adresse = ?, ville = ?, quartier = ?, horaires = ? "
                            + "WHERE id = ? AND gestionnaire_id = ?")) {
                ps.setString(1, p.getNom());
                ps.setString(2, p.getType());
                ps.setString(3, p.getAdresse());
                ps.setString(4, p.getVille());
                ps.setString(5, vide(p.getQuartier()));
                ps.setString(6, p.getHoraires());
                ps.setLong(7, p.getId());
                ps.setLong(8, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new SecurityException(ACCES_PARKING);
                }
            }
            return null;
        });
    }

    /** Ferme temporairement un parking publié, ou le rouvre (RG02). */
    public void definirFermeture(Long gestionnaireId, Long parkingId, boolean ferme) throws SQLException {
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE parking SET statut = ? WHERE id = ? AND gestionnaire_id = ? "
                            + "AND statut IN ('PUBLIE', 'FERME')")) {
                ps.setString(1, ferme ? Parking.FERME : Parking.PUBLIE);
                ps.setLong(2, parkingId);
                ps.setLong(3, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException(
                            "Impossible : seul un de vos parkings déjà validé par l'administrateur peut être fermé ou rouvert.");
                }
            }
            return null;
        });
    }

    public void modifierHoraires(Long gestionnaireId, Long parkingId, String horaires) throws SQLException {
        if (!Parking.horairesValides(horaires)) {
            throw new IllegalArgumentException("Horaires invalides. Format attendu : 06:00-23:00 ou 24h/24.");
        }
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE parking SET horaires = ? WHERE id = ? AND gestionnaire_id = ?")) {
                ps.setString(1, horaires.trim());
                ps.setLong(2, parkingId);
                ps.setLong(3, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new SecurityException(ACCES_PARKING);
                }
            }
            return null;
        });
    }

    // ------------------------------------------------------------------ Places

    public List<Place> listerPlaces(Long gestionnaireId, Long parkingId) throws SQLException {
        return transaction(c -> {
            verifierProprietaire(c, gestionnaireId, parkingId);
            return chargerPlaces(c, parkingId);
        });
    }

    public Place ajouterPlace(Long gestionnaireId, Long parkingId, int numero, boolean reservable) throws SQLException {
        return transaction(c -> {
            verifierProprietaire(c, gestionnaireId, parkingId);
            // On charge le parking avec ses places pour appliquer la règle métier de Parking.ajouterPlace()
            Parking parking = new Parking(parkingId, null, null, null, null, null, null, null, gestionnaireId);
            parking.getPlaces().addAll(chargerPlaces(c, parkingId));
            Place place = new Place(null, numero, Place.LIBRE, reservable, parkingId);
            parking.ajouterPlace(place);

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO place (numero, statut_physique, est_reservable, parking_id) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, numero);
                ps.setString(2, Place.LIBRE);
                ps.setBoolean(3, reservable);
                ps.setLong(4, parkingId);
                ps.executeUpdate();
                try (ResultSet cles = ps.getGeneratedKeys()) {
                    cles.next();
                    place.setId(cles.getLong(1));
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new IllegalArgumentException("La place n°" + numero + " existe déjà dans ce parking.");
            }
            return place;
        });
    }

    public void modifierReservable(Long gestionnaireId, Long placeId, boolean reservable) throws SQLException {
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE place SET est_reservable = ? WHERE id = ? "
                            + "AND parking_id IN (SELECT id FROM parking WHERE gestionnaire_id = ?)")) {
                ps.setBoolean(1, reservable);
                ps.setLong(2, placeId);
                ps.setLong(3, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new SecurityException(ACCES_PLACE);
                }
            }
            return null;
        });
    }

    /** Met à jour l'état physique officiel d'une place et l'enregistre dans HISTORIQUE_STATUT (RG04). */
    public void mettreAJourEtatPlace(Long gestionnaireId, Long placeId, String nouvelEtat) throws SQLException {
        if (!Place.etatValide(nouvelEtat)) {
            throw new IllegalArgumentException("État physique invalide : " + nouvelEtat);
        }
        transaction(c -> {
            String ancienEtat;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT statut_physique FROM place WHERE id = ? "
                            + "AND parking_id IN (SELECT id FROM parking WHERE gestionnaire_id = ?) FOR UPDATE")) {
                ps.setLong(1, placeId);
                ps.setLong(2, gestionnaireId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SecurityException(ACCES_PLACE);
                    }
                    ancienEtat = rs.getString(1);
                }
            }
            if (ancienEtat.equals(nouvelEtat)) {
                throw new IllegalArgumentException("La place est déjà dans l'état " + nouvelEtat + ".");
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE place SET statut_physique = ? WHERE id = ?")) {
                ps.setString(1, nouvelEtat);
                ps.setLong(2, placeId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO historique_statut (ancien_statut, nouveau_statut, source, place_id, utilisateur_id) "
                            + "VALUES (?, ?, 'GESTIONNAIRE', ?, ?)")) {
                ps.setString(1, ancienEtat);
                ps.setString(2, nouvelEtat);
                ps.setLong(3, placeId);
                ps.setLong(4, gestionnaireId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ------------------------------------------------------------------ Tarifs

    public List<Tarif> listerTarifs(Long gestionnaireId, Long parkingId) throws SQLException {
        return transaction(c -> {
            verifierProprietaire(c, gestionnaireId, parkingId);
            List<Tarif> liste = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, type_tarif, montant, unite, parking_id FROM tarif WHERE parking_id = ? ORDER BY id")) {
                ps.setLong(1, parkingId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(new Tarif(rs.getLong("id"), rs.getString("type_tarif"),
                                rs.getDouble("montant"), rs.getString("unite"), rs.getLong("parking_id")));
                    }
                }
            }
            return liste;
        });
    }

    public Tarif ajouterTarif(Long gestionnaireId, Long parkingId, String typeTarif, double montant,
                              String unite) throws SQLException {
        Tarif tarif = new Tarif(null, typeTarif, montant, unite, parkingId); // valide les données
        return transaction(c -> {
            verifierProprietaire(c, gestionnaireId, parkingId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO tarif (type_tarif, montant, unite, parking_id) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, tarif.getTypeTarif());
                ps.setDouble(2, tarif.getMontant());
                ps.setString(3, tarif.getUnite());
                ps.setLong(4, parkingId);
                ps.executeUpdate();
                try (ResultSet cles = ps.getGeneratedKeys()) {
                    cles.next();
                    tarif.setId(cles.getLong(1));
                }
            }
            return tarif;
        });
    }

    public void modifierTarif(Long gestionnaireId, Tarif tarif) throws SQLException {
        Tarif.verifier(tarif.getTypeTarif(), tarif.getMontant(), tarif.getUnite());
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE tarif SET type_tarif = ?, montant = ?, unite = ? WHERE id = ? "
                            + "AND parking_id IN (SELECT id FROM parking WHERE gestionnaire_id = ?)")) {
                ps.setString(1, tarif.getTypeTarif());
                ps.setDouble(2, tarif.getMontant());
                ps.setString(3, tarif.getUnite());
                ps.setLong(4, tarif.getId());
                ps.setLong(5, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new SecurityException(ACCES_TARIF);
                }
            }
            return null;
        });
    }

    public void supprimerTarif(Long gestionnaireId, Long tarifId) throws SQLException {
        transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM tarif WHERE id = ? "
                            + "AND parking_id IN (SELECT id FROM parking WHERE gestionnaire_id = ?)")) {
                ps.setLong(1, tarifId);
                ps.setLong(2, gestionnaireId);
                if (ps.executeUpdate() == 0) {
                    throw new SecurityException(ACCES_TARIF);
                }
            }
            return null;
        });
    }

    // ------------------------------------------------------------------ Outils internes

    private void verifierProprietaire(Connection c, Long gestionnaireId, Long parkingId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM parking WHERE id = ? AND gestionnaire_id = ?")) {
            ps.setLong(1, parkingId);
            ps.setLong(2, gestionnaireId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SecurityException(ACCES_PARKING);
                }
            }
        }
    }

    private List<Place> chargerPlaces(Connection c, Long parkingId) throws SQLException {
        List<Place> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, numero, statut_physique, est_reservable, parking_id FROM place "
                        + "WHERE parking_id = ? ORDER BY numero")) {
            ps.setLong(1, parkingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Place(rs.getLong("id"), rs.getInt("numero"), rs.getString("statut_physique"),
                            rs.getBoolean("est_reservable"), rs.getLong("parking_id")));
                }
            }
        }
        return liste;
    }

    private Parking versParking(ResultSet rs) throws SQLException {
        return new Parking(rs.getLong("id"), rs.getString("nom"), rs.getString("type"), rs.getString("adresse"),
                rs.getString("ville"), rs.getString("quartier"), rs.getString("horaires"),
                rs.getString("statut"), rs.getLong("gestionnaire_id"));
    }

    private static String vide(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }


    // Villes contenant au moins un parking publié.
    public List<String> listerVillesPubliques() throws SQLException {
        String sql = "SELECT DISTINCT ville FROM parking " + "WHERE statut = ? ORDER BY ville";
        List<String> villes = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Parking.PUBLIE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ville = rs.getString("ville");
                    if (ville != null && !ville.isBlank()) villes.add(ville);
                }
            }
        }
        return villes;
    }

    // Parkings publiés d'une ville, visibles par les conducteurs.
    public List<Parking> rechercherParkingsPublics(String ville) throws SQLException {
        if (ville == null || ville.isBlank()) return new ArrayList<>();

        String sql = "SELECT id, nom, type, adresse, ville, quartier, horaires, "
                + "statut, gestionnaire_id FROM parking "
                + "WHERE statut = ? AND LOWER(ville) = LOWER(?) ORDER BY nom";
        List<Parking> parkings = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Parking.PUBLIE);
            ps.setString(2, ville.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long gestionnaire = rs.getLong("gestionnaire_id");
                    Long gestionnaireId = rs.wasNull() ? null : gestionnaire;

                    parkings.add(new Parking(
                            rs.getLong("id"),
                            rs.getString("nom"),
                            rs.getString("type"),
                            rs.getString("adresse"),
                            rs.getString("ville"),
                            rs.getString("quartier"),
                            rs.getString("horaires"),
                            rs.getString("statut"),
                            gestionnaireId
                    ));
                }
            }
        }
        return parkings;
    }

    // Places actuellement réservables d'un parking publié.
    // La disponibilité sur le créneau est contrôlée ensuite par ReservationService.
    public List<Place> listerPlacesReservables(Long parkingId) throws SQLException {
        if (parkingId == null) throw new IllegalArgumentException("Parking obligatoire.");

        String sql = "SELECT pl.id, pl.numero, pl.statut_physique, "
                + "pl.est_reservable, pl.parking_id "
                + "FROM place pl JOIN parking pa ON pa.id = pl.parking_id "
                + "WHERE pa.id = ? AND pa.statut = ? "
                + "AND pl.est_reservable = TRUE AND pl.statut_physique = ? "
                + "ORDER BY pl.numero";

        List<Place> places = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, parkingId);
            ps.setString(2, Parking.PUBLIE);
            ps.setString(3, Place.LIBRE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    places.add(new Place(
                            rs.getLong("id"),
                            rs.getInt("numero"),
                            rs.getString("statut_physique"),
                            rs.getBoolean("est_reservable"),
                            rs.getLong("parking_id")
                    ));
                }
            }
        }
        return places;
    }

}
