package model;
import java.time.LocalDate;


public class Signalement {
    private Long id;
    private String type;
    private String description;
    private LocalDate dateCreation;
    private EnumStatut statutValidation;
    private String commentaireGestionnaire;
    private Place place;
    private Notifiable auteur;

    public Signalement(Long id, String type, String description, Place place, Notifiable auteur) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.place = place;
        this.auteur = auteur;
        this.dateCreation = LocalDate.now();
        this.statutValidation = EnumStatut.EN_ATTENTE; // état de départ
    }

    public void accepter() {
        verifierEnAttente();
        this.statutValidation = EnumStatut.ACCEPTE;
    }

    public void rejeter() {
        verifierEnAttente();
        this.statutValidation = EnumStatut.REJETE;
    }

    /** Mémorise le commentaire du gestionnaire (après accepter ou rejeter). */
    public void enregistrerDecision(String commentaire) {
        if (statutValidation == EnumStatut.EN_ATTENTE) {
            throw new IllegalStateException("Aucune décision prise pour ce signalement");
        }
        this.commentaireGestionnaire = commentaire;
    }

    /** Règle métier : on ne traite un signalement qu'une seule fois. */
    private void verifierEnAttente() {
        if (statutValidation != EnumStatut.EN_ATTENTE) {
            throw new IllegalStateException("Signalement déjà traité : " + statutValidation);
        }
    }

    public enum EnumStatut {
        EN_ATTENTE,
        ACCEPTE,
        REJETE
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public LocalDate getDateCreation() { return dateCreation; }
    public EnumStatut getStatutValidation() { return statutValidation; }
    public String getCommentaireGestionnaire() { return commentaireGestionnaire; }
    public Place getPlace() { return place; }
    public Notifiable getAuteur() { return auteur; }

}
