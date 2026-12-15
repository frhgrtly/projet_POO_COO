package model;

import java.time.LocalDateTime;

public interface Reservable {

    boolean verifierDisponibilite(LocalDateTime dateDebut, LocalDateTime dateFin);

    boolean reserver(Reservation reservation);

    boolean annulerReservation(Reservation reservation);
}
