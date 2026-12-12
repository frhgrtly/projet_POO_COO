package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ReservationView {

    public Parent getView() {

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        HBox topBar = new HBox();
        topBar.getStyleClass().add("top-navbar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN");
        brand.getStyleClass().add("navbar-brand");

        topBar.getChildren().add(brand);
        root.setTop(topBar);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setMaxWidth(750);
        content.setAlignment(Pos.TOP_CENTER);

        Label pageTitle = new Label("Nouvelle réservation");
        pageTitle.getStyleClass().add("card-title");

        Label description = new Label("Réservez votre place de stationnement en quelques étapes.");
        description.getStyleClass().add("hint-label");

        VBox card = new VBox(18);
        card.getStyleClass().add("content-card");

        Label formTitle = new Label("Détails de la réservation");
        formTitle.getStyleClass().add("section-title");

        ComboBox<String> cmbPlace = new ComboBox<>();
        cmbPlace.setPromptText("Sélectionnez une place");
        cmbPlace.setMaxWidth(Double.MAX_VALUE);

        DatePicker dateDebut = new DatePicker();
        dateDebut.setPromptText("Date de début");

        TextField heureDebut = new TextField();
        heureDebut.setPromptText("Exemple : 08:30");

        DatePicker dateFin = new DatePicker();
        dateFin.setPromptText("Date de fin");

        TextField heureFin = new TextField();
        heureFin.setPromptText("Exemple : 10:30");

        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);

        form.add(new Label("Place"), 0, 0);
        form.add(cmbPlace, 1, 0);

        form.add(new Label("Date de début"), 0, 1);
        form.add(dateDebut, 1, 1);

        form.add(new Label("Heure de début"), 0, 2);
        form.add(heureDebut, 1, 2);

        form.add(new Label("Date de fin"), 0, 3);
        form.add(dateFin, 1, 3);

        form.add(new Label("Heure de fin"), 0, 4);
        form.add(heureFin, 1, 4);

        GridPane.setHgrow(cmbPlace, Priority.ALWAYS);
        GridPane.setHgrow(dateDebut, Priority.ALWAYS);
        GridPane.setHgrow(heureDebut, Priority.ALWAYS);
        GridPane.setHgrow(dateFin, Priority.ALWAYS);
        GridPane.setHgrow(heureFin, Priority.ALWAYS);

        cmbPlace.setMaxWidth(Double.MAX_VALUE);
        dateDebut.setMaxWidth(Double.MAX_VALUE);
        heureDebut.setMaxWidth(Double.MAX_VALUE);
        dateFin.setMaxWidth(Double.MAX_VALUE);
        heureFin.setMaxWidth(Double.MAX_VALUE);

        Button btnConfirmer = new Button("Confirmer la réservation");
        btnConfirmer.getStyleClass().add("btn-primary");

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("hint-label");

        card.getChildren().addAll(formTitle, new Separator(), form, btnConfirmer, lblMessage);
        content.getChildren().addAll(pageTitle, description, card);
        root.setCenter(content);

        return root;
    }
}