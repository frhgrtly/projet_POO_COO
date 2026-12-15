package model;

import java.time.LocalDateTime;

public class Reservation {
    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String CONFIRMEE = "CONFIRMEE";
    public static final String ANNULEE = "ANNULEE";

    private Long id;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String statut;
    private Double montantEstime;

    public Reservation(Long id, LocalDateTime dateDebut, LocalDateTime dateFin, Double montantEstime) {
        if (dateDebut == null || dateFin == null || !dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être antérieure à la date de fin.");
        }
        if (montantEstime == null || montantEstime < 0 || !Double.isFinite(montantEstime)) {
            throw new IllegalArgumentException("Montant estimé invalide.");
        }

        this.id = id;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montantEstime = montantEstime;
        this.statut = EN_ATTENTE;
    }

    // Constructeur utilisé lors du chargement depuis la base.
    public Reservation(Long id, LocalDateTime dateDebut, LocalDateTime dateFin, String statut, Double montantEstime) {
        this(id, dateDebut, dateFin, montantEstime);
        if (!EN_ATTENTE.equals(statut) && !CONFIRMEE.equals(statut) && !ANNULEE.equals(statut)) {
            throw new IllegalArgumentException("Statut de réservation invalide : " + statut);
        }
        this.statut = statut;
    }

    public void confirmer() {
        if (!EN_ATTENTE.equals(statut)) {
            throw new IllegalStateException("Seule une réservation en attente peut être confirmée.");
        }
        statut = CONFIRMEE;
    }

    public void annuler() {
        if (ANNULEE.equals(statut)) {
            throw new IllegalStateException("Cette réservation est déjà annulée.");
        }
        statut = ANNULEE;
    }

    public boolean verifierChevauchement(Reservation autre) {
        if (autre == null) return false;
        return dateDebut.isBefore(autre.dateFin) && autre.dateDebut.isBefore(dateFin);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public String getStatut() { return statut; }
    public Double getMontantEstime() { return montantEstime; }
    public void setMontantEstime(Double montantEstime) { this.montantEstime = montantEstime; }
}
