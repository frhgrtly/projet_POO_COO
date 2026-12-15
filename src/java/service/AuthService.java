package service;

import model.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comptes et connexion. Les données sont lues et écrites dans la base MySQL
 * (tables utilisateur, parking, notification), comme ParkingService.
 */
public class AuthService {
    private static AuthService instance;
    private Utilisateur utilisateurConnecte;

    /** Petit objet pour l'écran de validation des parkings de l'administrateur (AdminView). */
    public static class ParkingValidationItem {
        private final Long id;
        private final String nom;
        private final String type;
        private final String villeQuartier;
        private final String gestionnaireEmail;
        private String statut; // EN_ATTENTE, VALIDE, REFUSE

        public ParkingValidationItem(Long id, String nom, String type, String villeQuartier, String gestionnaireEmail, String statut) {
            this.id = id;
            this.nom = nom;
            this.type = type;
            this.villeQuartier = villeQuartier;
            this.gestionnaireEmail = gestionnaireEmail;
            this.statut = statut;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getType() { return type; }
        public String getVilleQuartier() { return villeQuartier; }
        public String getGestionnaireEmail() { return gestionnaireEmail; }
        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
    }

    private AuthService() {
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public String hacherMotDePasse(String motDePasseClair) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(motDePasseClair.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur de hachage SHA-256", e);
        }
    }

    // ------------------------------------------------------------------ Connexion

    public Utilisateur authentifier(String email, String motDePasseClair) throws IllegalArgumentException {
        if (email == null || email.isBlank() || motDePasseClair == null || motDePasseClair.isBlank()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            Utilisateur u = chargerParEmail(c, email.trim().toLowerCase());
            if (u == null) {
                throw new IllegalArgumentException("Aucun compte trouvé avec cet e-mail.");
            }
            if (!u.isActif()) {
                throw new IllegalStateException("Ce compte a été désactivé par l'administrateur.");
            }
            if (!u.seConnecter(hacherMotDePasse(motDePasseClair))) {
                throw new IllegalArgumentException("Mot de passe incorrect.");
            }
            chargerNotifications(c, u);
            if (u instanceof Gestionnaire g) {
                chargerParkingsDuGestionnaire(c, g);
            }
            this.utilisateurConnecte = u;
            return u;
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    public Conducteur inscrireConducteur(String nom, String email, String motDePasseClair, String confirmationMdp) {
        if (nom == null || nom.isBlank() || email == null || email.isBlank() || motDePasseClair == null || motDePasseClair.isBlank()) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }
        if (motDePasseClair.length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        if (!motDePasseClair.equals(confirmationMdp)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
        String key = email.trim().toLowerCase();
        String message = "Bienvenue sur PARKGREEN ! Votre compte conducteur est actif.";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (emailExiste(c, key, null)) {
                    throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
                }
                long id;
                String hash = hacherMotDePasse(motDePasseClair);
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO utilisateur (nom, email, mot_de_passe_hache, role) VALUES (?, ?, ?, 'CONDUCTEUR')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nom.trim());
                    ps.setString(2, key);
                    ps.setString(3, hash);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        id = cles.getLong(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO notification (message, utilisateur_id) VALUES (?, ?)")) {
                    ps.setString(1, message);
                    ps.setLong(2, id);
                    ps.executeUpdate();
                }
                c.commit();
                Conducteur nouveau = new Conducteur(id, nom.trim(), key, hash);
                nouveau.envoyerNotification(message);
                return nouveau;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    public void mettreAJourProfil(Utilisateur u, String nouveauNom, String nouvelEmail, String nouveauMdpClair) {
        String newKey = nouvelEmail.trim().toLowerCase();
        try (Connection c = DatabaseConnection.getConnection()) {
            if (emailExiste(c, newKey, u.getId())) {
                throw new IllegalArgumentException("Ce nouvel e-mail est déjà attribué à un autre compte.");
            }
            u.modifierProfil(nouveauNom, newKey);
            if (nouveauMdpClair != null && !nouveauMdpClair.isBlank()) {
                u.setMotDePasseHache(hacherMotDePasse(nouveauMdpClair));
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE utilisateur SET nom = ?, email = ?, mot_de_passe_hache = ? WHERE id = ?")) {
                ps.setString(1, u.getNom());
                ps.setString(2, u.getEmail().toLowerCase());
                ps.setString(3, u.getMotDePasseHache());
                ps.setLong(4, u.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }

    // ------------------------------------------------------------------ Administration

    public List<Utilisateur> getTousLesUtilisateurs() {
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, nom, email, mot_de_passe_hache, role, actif FROM utilisateur ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(versUtilisateur(rs));
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        return liste;
    }

    /** Fiches de parkings en attente de validation par l'administrateur (BF11). */
    public List<ParkingValidationItem> getParkingsSoumis() {
        List<ParkingValidationItem> liste = new ArrayList<>();
        String sql = "SELECT p.id, p.nom, p.type, p.ville, p.quartier, u.email "
                + "FROM parking p JOIN utilisateur u ON u.id = p.gestionnaire_id "
                + "WHERE p.statut = 'EN_ATTENTE_VALIDATION' ORDER BY p.id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String quartier = rs.getString("quartier");
                String lieu = rs.getString("ville") + (quartier == null ? "" : " - " + quartier);
                String type = "PUBLIC".equals(rs.getString("type")) ? "Public" : "Privé";
                liste.add(new ParkingValidationItem(rs.getLong("id"), rs.getString("nom"), type,
                        lieu, rs.getString("email"), "EN_ATTENTE"));
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        return liste;
    }

    /** Valide (PUBLIE) ou refuse (REFUSE) une fiche en attente, et prévient le gestionnaire (RG05). */
    public void validerParking(Long parkingId, boolean valide) {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String nom;
                long gestionnaireId;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT nom, gestionnaire_id FROM parking "
                                + "WHERE id = ? AND statut = 'EN_ATTENTE_VALIDATION' FOR UPDATE")) {
                    ps.setLong(1, parkingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Cette fiche n'est plus en attente de validation.");
                        }
                        nom = rs.getString("nom");
                        gestionnaireId = rs.getLong("gestionnaire_id");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE parking SET statut = ? WHERE id = ?")) {
                    ps.setString(1, valide ? "PUBLIE" : "REFUSE");
                    ps.setLong(2, parkingId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO notification (message, utilisateur_id) VALUES (?, ?)")) {
                    ps.setString(1, "Votre fiche de parking « " + nom + " » a été "
                            + (valide ? "validée et publiée." : "refusée par l'administrateur."));
                    ps.setLong(2, gestionnaireId);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    /** Active ou suspend un compte (BF12). */
    public void definirActif(Long utilisateurId, boolean actif) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE utilisateur SET actif = ? WHERE id = ?")) {
            ps.setBoolean(1, actif);
            ps.setLong(2, utilisateurId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    // ------------------------------------------------------------------ Outils internes

    private Utilisateur chargerParEmail(Connection c, String emailMinuscule) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, nom, email, mot_de_passe_hache, role, actif FROM utilisateur WHERE LOWER(email) = ?")) {
            ps.setString(1, emailMinuscule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? versUtilisateur(rs) : null;
            }
        }
    }

    private Utilisateur versUtilisateur(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nom = rs.getString("nom");
        String email = rs.getString("email");
        String hash = rs.getString("mot_de_passe_hache");
        Utilisateur u;
        switch (rs.getString("role")) {
            case "ADMINISTRATEUR" -> u = new Administrateur(id, nom, email, hash);
            case "GESTIONNAIRE" -> u = new Gestionnaire(id, nom, email, hash);
            default -> u = new Conducteur(id, nom, email, hash);
        }
        u.setActif(rs.getBoolean("actif"));
        return u;
    }

    private void chargerNotifications(Connection c, Utilisateur u) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT message FROM notification WHERE utilisateur_id = ? ORDER BY date_creation DESC, id DESC")) {
            ps.setLong(1, u.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    u.getNotifications().add(rs.getString(1));
                }
            }
        }
    }

    private void chargerParkingsDuGestionnaire(Connection c, Gestionnaire g) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM parking WHERE gestionnaire_id = ?")) {
            ps.setLong(1, g.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    g.getParkingIdsAssocies().add(rs.getLong(1));
                }
            }
        }
    }

    private boolean emailExiste(Connection c, String emailMinuscule, Long exclureId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM utilisateur WHERE LOWER(email) = ? AND id <> ?")) {
            ps.setString(1, emailMinuscule);
            ps.setLong(2, exclureId == null ? -1L : exclureId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private IllegalStateException erreurBase(SQLException e) {
        return new IllegalStateException("Erreur base de données : " + e.getMessage(), e);
    }
}