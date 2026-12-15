package model;

import javafx.scene.Parent;
import view.DashboardGestionnaireView;

import java.util.ArrayList;
import java.util.List;

public class Gestionnaire extends Utilisateur {

    private final List<Long> parkingIdsAssocies = new ArrayList<>();

    public Gestionnaire(Long id, String nom, String email, String motDePasseHache) {
        super(id, nom, email, motDePasseHache, "GESTIONNAIRE");
    }

    @Override
    public Parent getEcranAccueil() {
        return new DashboardGestionnaireView(this).getView();
    }

    public boolean estProprietaireDuParking(Long parkingId) {
        return parkingIdsAssocies.contains(parkingId);
    }

    public void gererParking(Long parkingId) {
        if (!estProprietaireDuParking(parkingId)) {
            throw new SecurityException(
                    "Accès refusé : ce parking n'est pas associé à ce gestionnaire.");
        }
    }

    public void gererPlace(Long parkingId, int numeroPlace) {
        gererParking(parkingId);
    }

    public void mettreAJourEtat(Long parkingId, Long placeId, String nouvelEtat) {
        gererParking(parkingId);
    }

    public void consulterReservations(Long parkingId) {
        gererParking(parkingId);
    }

    public List<Long> getParkingIdsAssocies() { return parkingIdsAssocies; }


    public void traiterSignalement(Signalement s, boolean accepte, String commentaire) {
        if (accepte) {
            s.accepter();
        } else {
            s.rejeter();
        }
        s.enregistrerDecision(commentaire);
        if (accepte) {
            Place place = s.getPlace();
            String ancienEtat = place.getStatutPhysique();

            place.changerEtat(Place.INACCESSIBLE);

            HistoriqueStatut h = new HistoriqueStatut(null, ancienEtat, Place.INACCESSIBLE,
                    "Signalement #" + s.getId());
            h.enregistrerChangement();
        }

        String message = accepte
                ? "Votre signalement #" + s.getId() + " a été accepté"
                : "Votre signalement #" + s.getId() + " a été rejeté : " + commentaire;
        s.getAuteur().envoyerNotification(message);
    }
}

