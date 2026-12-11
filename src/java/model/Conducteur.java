package model;

import view.ProfilView;
import javafx.scene.Parent;

public class Conducteur extends Utilisateur {

    public Conducteur(Long id, String nom, String email, String motDePasseHache) {
        super(id, nom, email, motDePasseHache, "CONDUCTEUR");
    }

    @Override
    public Parent getEcranAccueil() {
        // Connects to Ines/Hiba's Search & Reservation dashboard; defaults to ProfilView until merged
        return new ProfilView(this).getView();
    }

    public void rechercherParking(String villeOuQuartier) {
        System.out.println("Recherche de parkings à : " + villeOuQuartier);
    }

    public void reserver(Long placeId) {
        System.out.println("Demande de réservation pour la place #" + placeId);
    }

    public void annulerReservation(Long reservationId) {
        System.out.println("Annulation de la réservation #" + reservationId);
    }

    public void signaler(Long placeId, String typeSignalement) {
        System.out.println("Signalement (" + typeSignalement + ") envoyé pour la place #" + placeId);
    }

    public void consulterEcoScore() {
        System.out.println("Consultation de l'EcoScore de " + this.nom);
    }
}
