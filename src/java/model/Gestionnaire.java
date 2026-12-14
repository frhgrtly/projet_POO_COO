package model;

import view.ProfilView;
import javafx.scene.Parent;
import java.util.ArrayList;
import java.util.List;

public class Gestionnaire extends Utilisateur {
    private List<Long> parkingIdsAssocies = new ArrayList<>();

    public Gestionnaire(Long id, String nom, String email, String motDePasseHache) {
        super(id, nom, email, motDePasseHache, "GESTIONNAIRE");
    }

    @Override
    public Parent getEcranAccueil() {
        // Connects to Mariem's Parking Management dashboard; defaults to ProfilView until merged
        return new ProfilView(this).getView();
    }

    public boolean estProprietaireDuParking(Long parkingId) {
        return parkingIdsAssocies.contains(parkingId);
    }

    public void gererParking(Long parkingId) {
        if (!estProprietaireDuParking(parkingId)) {
            throw new SecurityException("Accès refusé : ce parking n'est pas associé à ce gestionnaire.");
        }
    }

    public void gererPlace(Long parkingId, int numeroPlace) {
        gererParking(parkingId);
    }

    public void mettreAJourEtat(Long parkingId, Long placeId, String nouvelEtat) {
        gererParking(parkingId);
    }

    public void traiterSignalement(Long signalementId, boolean accepter) {
        System.out.println("Signalement #" + signalementId + (accepter ? " accepté" : " rejeté"));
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
            String ancien = place.getStatutPhysique();
            String nouveau = "HORS_SERVICE";   // à convenir avec l'équipe

            place.changerEtat(nouveau);

            HistoriqueStatut h = new HistoriqueStatut(null, ancien, nouveau,
                    "Signalement #" + s.getId());
            h.enregistrerChangement();
            place.ajouterHistorique(h);
        }

        // 3. On prévient le conducteur qui avait fait le signalement
        String message = accepte
                ? "Votre signalement #" + s.getId() + " a été accepté"
                : "Votre signalement #" + s.getId() + " a été rejeté : " + commentaire;
        s.getAuteur().envoyerNotification(message);
    }
}
