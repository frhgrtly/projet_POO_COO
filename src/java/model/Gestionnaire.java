package model;
import view.GestionParkingsView;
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
        return new GestionParkingsView(this).getView();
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
}
