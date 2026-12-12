package model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class Tarif {
    public static final String HEURE = "heure";
    public static final String JOUR = "jour";
    public static final List<String> UNITES = List.of(HEURE, JOUR);

    private Long id;
    private String typeTarif;
    private double montant;
    private String unite;
    private Long parkingId;

    public Tarif(Long id, String typeTarif, double montant, String unite, Long parkingId) {
        verifier(typeTarif, montant, unite);
        this.id = id;
        this.typeTarif = typeTarif.trim();
        this.montant = montant;
        this.unite = unite;
        this.parkingId = parkingId;
    }

    /** Valide les données d'un tarif (utilisé aussi par ParkingService avant l'enregistrement). */
    public static void verifier(String typeTarif, double montant, String unite) {
        if (typeTarif == null || typeTarif.isBlank()) {
            throw new IllegalArgumentException("Le type de tarif est obligatoire.");
        }
        if (Double.isNaN(montant) || Double.isInfinite(montant) || montant < 0) {
            throw new IllegalArgumentException("Le montant doit être un nombre positif ou nul.");
        }
        if (unite == null || !UNITES.contains(unite)) {
            throw new IllegalArgumentException("Unité de facturation invalide (heure ou jour).");
        }
    }

    /** Montant estimé pour un créneau : toute heure (ou journée) commencée est facturée. */
    public double calculerMontantEstime(LocalDateTime debut, LocalDateTime fin) {
        if (debut == null || fin == null || !debut.isBefore(fin)) {
            throw new IllegalArgumentException("Créneau invalide : la fin doit être après le début.");
        }
        long minutes = Duration.between(debut, fin).toMinutes();
        double diviseur = JOUR.equals(unite) ? 1440.0 : 60.0;
        double total = Math.ceil(minutes / diviseur) * montant;
        return Math.round(total * 100.0) / 100.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTypeTarif() { return typeTarif; }
    public double getMontant() { return montant; }
    public String getUnite() { return unite; }
    public Long getParkingId() { return parkingId; }

    public void modifier(String typeTarif, double montant, String unite) {
        verifier(typeTarif, montant, unite);
        this.typeTarif = typeTarif.trim();
        this.montant = montant;
        this.unite = unite;
    }

    @Override
    public String toString() {
        return typeTarif + " : " + String.format("%.2f DT / %s", montant, unite);
    }
}
