package service;

import model.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class AuthService {
    private static AuthService instance;
    private final Map<String, Utilisateur> utilisateursParEmail = new LinkedHashMap<>();
    private final List<ParkingValidationItem> parkingsEnAttente = new ArrayList<>();
    private Utilisateur utilisateurConnecte;
    private long nextUserId = 1L;

    // Lightweight DTO for Admin Parking Validation screen until Mariem's Parking class is merged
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
        // Seed demo accounts (all passwords: "1234")
        String defaultHash = hacherMotDePasse("1234");
        enregistrerUtilisateurInterne(new Administrateur(nextUserId++, "Farah Admin", "admin@parkgreen.tn", defaultHash));

        Gestionnaire gest = new Gestionnaire(nextUserId++, "Karim Gestionnaire", "gest@parkgreen.tn", defaultHash);
        gest.getParkingIdsAssocies().add(101L);
        enregistrerUtilisateurInterne(gest);

        enregistrerUtilisateurInterne(new Conducteur(nextUserId++, "Sami Conducteur", "conducteur@parkgreen.tn", defaultHash));

        // Seed demo parking submissions for BF11 validation
        parkingsEnAttente.add(new ParkingValidationItem(101L, "Parking Les Berges du Lac", "Privé", "Tunis - Lac 1", "gest@parkgreen.tn", "EN_ATTENTE"));
        parkingsEnAttente.add(new ParkingValidationItem(102L, "Parking Municipal Centre", "Public", "Sousse - Centre", "gest@parkgreen.tn", "EN_ATTENTE"));
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    private void enregistrerUtilisateurInterne(Utilisateur u) {
        utilisateursParEmail.put(u.getEmail().toLowerCase(), u);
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

    public Utilisateur authentifier(String email, String motDePasseClair) throws IllegalArgumentException {
        if (email == null || email.isBlank() || motDePasseClair == null || motDePasseClair.isBlank()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        }
        Utilisateur u = utilisateursParEmail.get(email.trim().toLowerCase());
        if (u == null) {
            throw new IllegalArgumentException("Aucun compte trouvé avec cet e-mail.");
        }
        if (!u.isActif()) {
            throw new IllegalStateException("Ce compte a été désactivé par l'administrateur.");
        }
        if (!u.seConnecter(hacherMotDePasse(motDePasseClair))) {
            throw new IllegalArgumentException("Mot de passe incorrect.");
        }
        this.utilisateurConnecte = u;
        return u;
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
        if (utilisateursParEmail.containsKey(key)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }

        Conducteur nouveau = new Conducteur(nextUserId++, nom.trim(), key, hacherMotDePasse(motDePasseClair));
        nouveau.envoyerNotification("Bienvenue sur PARKGREEN ! Votre compte conducteur est actif.");
        enregistrerUtilisateurInterne(nouveau);
        return nouveau;
    }

    public void mettreAJourProfil(Utilisateur u, String nouveauNom, String nouvelEmail, String nouveauMdpClair) {
        String oldKey = u.getEmail().toLowerCase();
        String newKey = nouvelEmail.trim().toLowerCase();

        if (!oldKey.equals(newKey) && utilisateursParEmail.containsKey(newKey)) {
            throw new IllegalArgumentException("Ce nouvel e-mail est déjà attribué à un autre compte.");
        }

        u.modifierProfil(nouveauNom, newKey);
        if (nouveauMdpClair != null && !nouveauMdpClair.isBlank()) {
            u.setMotDePasseHache(hacherMotDePasse(nouveauMdpClair));
        }

        if (!oldKey.equals(newKey)) {
            utilisateursParEmail.remove(oldKey);
            utilisateursParEmail.put(newKey, u);
        }
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public List<Utilisateur> getTousLesUtilisateurs() { return new ArrayList<>(utilisateursParEmail.values()); }
    public List<ParkingValidationItem> getParkingsSoumis() { return parkingsEnAttente; }
}
