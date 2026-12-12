package view;

import model.Gestionnaire;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardGestionnaireView {

    private final Gestionnaire gestionnaire;

    public DashboardGestionnaireView(Gestionnaire gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        VBox contenu = new VBox(18);
        contenu.setPadding(new Insets(35));
        contenu.setAlignment(Pos.CENTER);

        Label titre = new Label("Espace Gestionnaire");
        titre.getStyleClass().add("card-title");
        Label bienvenue = new Label("Bienvenue " + gestionnaire.getNom());

        Button reservations = new Button("Consulter les réservations de mes parkings");
        Button profil = new Button("Mon profil");
        Button deconnexion = new Button("Se déconnecter");

        reservations.setMaxWidth(360);
        profil.setMaxWidth(360);
        deconnexion.setMaxWidth(360);

        reservations.setOnAction(e ->
                MainApp.changerVue(
                        new ReservationsGestionnaireView(gestionnaire.getId()).getView()));

        profil.setOnAction(e ->
                MainApp.changerVue(new ProfilView(gestionnaire).getView()));

        deconnexion.setOnAction(e -> {
            service.AuthService.getInstance().deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        contenu.getChildren().addAll(titre, bienvenue, reservations, profil, deconnexion);
        root.setCenter(contenu);
        return root;
    }
}
