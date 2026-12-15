package model;

import javafx.scene.Parent;
import view.DashboardConducteurView;

public class Conducteur extends Utilisateur {

    public Conducteur(Long id, String nom, String email, String motDePasseHache) {
        super(id, nom, email, motDePasseHache, "CONDUCTEUR");
    }

    @Override
    public Parent getEcranAccueil() {
        return new DashboardConducteurView(this).getView();
    }

    public void rechercherParking(String villeOuQuartier) {
        System.out.println("Recherche de parkings à : " + villeOuQuartier);
    }

    public void reserver(Long placeId) {
        System.out.println("La réservation est gérée par ReservationService.");
    }

    public void annulerReservation(Long reservationId) {
        System.out.println("L'annulation est gérée par ReservationService.");
    }

    public void signaler(Long placeId, String typeSignalement) {
        System.out.println("Le module SignalementService sera connecté par l'équipe.");
    }

    public void consulterEcoScore() {
        System.out.println("Le module EcoScore sera connecté par l'équipe.");
    }
}
