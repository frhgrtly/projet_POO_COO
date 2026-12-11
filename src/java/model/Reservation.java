package model;

import java.time.LocalDateTime;

public class Reservation {
    // Attributs de la réservation
    private Long id;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String statut;
    private Double montantEstime;

    // Les statuts possibles
    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String CONFIRMEE = "CONFIRMEE";
    public static final String ANNULEE = "ANNULEE";

    // Constructeur
    public Reservation(Long id, LocalDateTime dateDebut, LocalDateTime dateFin, Double montantEstime) {

        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        }

        if (!dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin.");
        }

        if (montantEstime == null || montantEstime < 0) {
            throw new IllegalArgumentException("Le montant estimé doit être positif ou nul.");
        }
        this.id = id;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montantEstime = montantEstime;
        this.statut = EN_ATTENTE;
    }

    // Confirmer une réservation
    public void confirmer() {

        if (!EN_ATTENTE.equals(statut)) {
            throw new IllegalStateException("Seule une réservation en attente peut être confirmée.");
        }
        this.statut = CONFIRMEE;
    }

    // Annuler une réservation
    public void annuler() {
        if (ANNULEE.equals(statut)) {
            throw new IllegalStateException("Cette réservation est déjà annulée.");
        }
        this.statut = ANNULEE;
    }

    // Vérifier le chevauchement entre deux réservations
    public boolean verifierChevauchement(Reservation autre) {
        if (autre == null) {return false;}
        return this.dateDebut.isBefore(autre.getDateFin()) && autre.getDateDebut().isBefore(this.dateFin);
    }

    // Getters et Setters
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public LocalDateTime getDateDebut() {return dateDebut;}
    public void setDateDebut(LocalDateTime dateDebut) {this.dateDebut = dateDebut;}
    public LocalDateTime getDateFin() {return dateFin;}
    public void setDateFin(LocalDateTime dateFin) {this.dateFin = dateFin;}
    public String getStatut() {return statut;}
    public Double getMontantEstime() {return montantEstime;}
    public void setMontantEstime(Double montantEstime) {this.montantEstime = montantEstime;}
}
