package model;

import javafx.scene.Parent;
import java.util.ArrayList;
import java.util.List;

public abstract class Utilisateur implements Notifiable {
    protected Long id;
    protected String nom;
    protected String email;
    protected String motDePasseHache;
    protected String role;

    protected boolean actif = true;
    protected List<String> notifications = new ArrayList<>();

    public Utilisateur(Long id, String nom, String email, String motDePasseHache, String role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHache = motDePasseHache;
        this.role = role;
    }

    // Méthode polymorphe remplacée par Conducteur, Gestionnaire et Administrateur
    public abstract Parent getEcranAccueil();

    public boolean seConnecter(String motDePasseSaisiHache) {
        return this.actif && this.motDePasseHache.equals(motDePasseSaisiHache);
    }

    public void modifierProfil(String nouveauNom, String nouvelEmail) {
        if (nouveauNom != null && !nouveauNom.isBlank()) {
            this.nom = nouveauNom.trim();
        }
        if (nouvelEmail != null && !nouvelEmail.isBlank()) {
            this.email = nouvelEmail.trim();
        }
    }

    @Override
    public void envoyerNotification(String message) {
        this.notifications.add(message);
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getMotDePasseHache() { return motDePasseHache; }
    public void setMotDePasseHache(String motDePasseHache) { this.motDePasseHache = motDePasseHache; }
    public String getRole() { return role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public List<String> getNotifications() { return notifications; }
}
