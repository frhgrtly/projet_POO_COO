package model;

import java.time.LocalDateTime;
import java.util.List;

public class Place implements Reservable {
    public static final String LIBRE = "LIBRE";
    public static final String OCCUPEE = "OCCUPEE";
    public static final String INACCESSIBLE = "INACCESSIBLE";
    public static final List<String> ETATS = List.of(LIBRE, OCCUPEE, INACCESSIBLE);

    private Long id;
    private int numero;
    private String statutPhysique;
    private boolean estReservable;
    private Long parkingId;

    public Place(Long id, int numero, String statutPhysique, boolean estReservable, Long parkingId) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Le numéro de place doit être un entier positif.");
        }
        verifierEtat(statutPhysique);
        this.id = id;
        this.numero = numero;
        this.statutPhysique = statutPhysique;
        this.estReservable = estReservable;
        this.parkingId = parkingId;
    }

    public static boolean etatValide(String etat) {
        return etat != null && ETATS.contains(etat);
    }

    private static void verifierEtat(String etat) {
        if (!etatValide(etat)) {
            throw new IllegalArgumentException("État physique invalide : " + etat + " (valeurs possibles : " + ETATS + ").");
        }
    }

    /**
     * Contrainte métier (4.5) : réservable seulement si estReservable = vrai ET si l'état physique le permet.
     * Choix retenu : une place INACCESSIBLE ne peut pas être réservée (à confirmer avec l'équipe).
     * Le chevauchement avec d'autres réservations est vérifié par ReservationService (base de données).
     */
    @Override
    public boolean verifierDisponibilite(LocalDateTime dateDebut, LocalDateTime dateFin) {
        if (dateDebut == null || dateFin == null || !dateDebut.isBefore(dateFin)) {
            return false;
        }
        return estReservable && !INACCESSIBLE.equals(statutPhysique);
    }

    @Override
    public boolean reserver(Reservation reservation) {
        return reservation != null
                && Reservation.CONFIRMEE.equals(reservation.getStatut())
                && verifierDisponibilite(reservation.getDateDebut(), reservation.getDateFin());
    }

    @Override
    public boolean annulerReservation(Reservation reservation) {
        return reservation != null && Reservation.ANNULEE.equals(reservation.getStatut());
    }

    public void changerEtat(String nouvelEtat) {
        verifierEtat(nouvelEtat);
        this.statutPhysique = nouvelEtat;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getNumero() { return numero; }
    public String getStatutPhysique() { return statutPhysique; }
    public boolean isEstReservable() { return estReservable; }
    public void setEstReservable(boolean estReservable) { this.estReservable = estReservable; }
    public Long getParkingId() { return parkingId; }
    public void setParkingId(Long parkingId) { this.parkingId = parkingId; }

    @Override
    public String toString() {
        return "Place " + numero + " (" + statutPhysique + ")";
    }
}
