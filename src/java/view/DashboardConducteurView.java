package view;

import model.Conducteur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardConducteurView {

    private final Conducteur conducteur;

    public DashboardConducteurView(Conducteur conducteur) {
        this.conducteur = conducteur;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        VBox contenu = new VBox(18);
        contenu.setPadding(new Insets(35));
        contenu.setAlignment(Pos.CENTER);

        Label titre = new Label("Bienvenue sur PARKGREEN");
        titre.getStyleClass().add("card-title");

        Label sousTitre = new Label("Bonjour " + conducteur.getNom() + ", que souhaitez-vous faire ?");
        sousTitre.getStyleClass().add("hint-label");

        Button rechercher = new Button("Rechercher un parking / Réserver");
        Button mesReservations = new Button("Consulter mes réservations");
        Button profil = new Button("Mon profil");
        Button deconnexion = new Button("Se déconnecter");

        rechercher.setMaxWidth(320);
        mesReservations.setMaxWidth(320);
        profil.setMaxWidth(320);
        deconnexion.setMaxWidth(320);

        rechercher.setOnAction(e -> MainApp.changerVue(new ReservationView(conducteur.getId()).getView()));

        mesReservations.setOnAction(e -> MainApp.changerVue(new MesReservationsView(conducteur.getId()).getView()));

        profil.setOnAction(e -> MainApp.changerVue(new ProfilView(conducteur).getView()));

        deconnexion.setOnAction(e -> {
            service.AuthService.getInstance().deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        contenu.getChildren().addAll(titre, sousTitre, rechercher, mesReservations, profil, deconnexion);
        root.setCenter(contenu);
        return root;
    }
}

