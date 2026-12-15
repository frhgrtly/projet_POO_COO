package model;

import view.AdminView;
import javafx.scene.Parent;

public class Administrateur extends Utilisateur {

    public Administrateur(Long id, String nom, String email, String motDePasseHache) {
        super(id, nom, email, motDePasseHache, "ADMINISTRATEUR");
    }

    @Override
    public Parent getEcranAccueil() {
        return new AdminView(this).getView();
    }

    public void validerParking(Long parkingId, boolean valide) {
        service.AuthService.getInstance().validerParking(parkingId, valide);
    }

    public void gererComptes(Utilisateur cible, boolean activer) {
        service.AuthService.getInstance().definirActif(cible.getId(), activer);
        cible.setActif(activer);
    }

    public void superviserPlateforme() {
        System.out.println("Supervision générale active par " + this.nom);
    }
}