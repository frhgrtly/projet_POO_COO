package view;

import model.Conducteur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DashboardConducteurView {

    private final Conducteur conducteur;

    public DashboardConducteurView(Conducteur conducteur) {
        this.conducteur = conducteur;
    }

    public Parent getView() {

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        // BARRE DE NAVIGATION

        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-navbar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN — Espace Conducteur");
        brand.getStyleClass().add("navbar-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnProfil = new Button(
                "Mon Profil (" + conducteur.getNom() + ")"
        );
        btnProfil.getStyleClass().add("btn-nav");

        btnProfil.setOnAction(e ->
                MainApp.changerVue(new ProfilView(conducteur).getView())
        );

        // Notifications
        Button btnNotifications = new Button("🔔");
        btnNotifications.getStyleClass().add("btn-nav");
        btnNotifications.setTooltip(new Tooltip("Notifications"));

        VBox notificationPopup = creerNotificationPopup();
        notificationPopup.setVisible(false);
        notificationPopup.setManaged(false);

        btnNotifications.setOnAction(e -> {
            notificationPopup.setVisible(!notificationPopup.isVisible());
            notificationPopup.setManaged(notificationPopup.isVisible());
        });

        Button btnLogout = new Button("Déconnexion");
        btnLogout.getStyleClass().add("btn-brown");

        btnLogout.setOnAction(e -> {
            service.AuthService.getInstance().deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        topBar.getChildren().addAll(
                brand,
                spacer,
                btnProfil,
                btnNotifications,
                btnLogout
        );

        root.setTop(topBar);

        // ONGLETS
        TabPane tabPane = new TabPane();

        tabPane.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabPane.getStyleClass().add("eco-tab-pane");

        // Onglet 1 : Formulaire de réservation
        Tab tabReservation = new Tab(
                "Recherche & Réservation",
                new ReservationView(conducteur.getId()).getView()
        );

        // Onglet 2 : Tableau des réservations
        Tab tabMesReservations = new Tab(
                "Mes Réservations",
                new MesReservationsView(conducteur.getId()).getView()
        );

        tabPane.getTabs().addAll(
                tabReservation,
                tabMesReservations
        );

        root.setCenter(tabPane);

        // ==============================
        // CONTENEUR AVEC NOTIFICATIONS
        // ==============================

        StackPane container = new StackPane(root, notificationPopup);

        StackPane.setAlignment(
                notificationPopup,
                Pos.TOP_RIGHT
        );

        StackPane.setMargin(
                notificationPopup,
                new Insets(65, 20, 0, 0)
        );

        return container;
    }

    // ==============================
    // FENÊTRE DES NOTIFICATIONS
    // ==============================

    private VBox creerNotificationPopup() {

        VBox popup = new VBox(12);
        popup.getStyleClass().add("content-card");

        popup.setPrefWidth(320);
        popup.setMaxHeight(350);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("Notifications");
        titre.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button fermer = new Button("✕");
        fermer.getStyleClass().add("btn-nav");

        ListView<String> liste = new ListView<>();

        liste.getItems().addAll(conducteur.getNotifications());

        liste.setPlaceholder(
                new Label("Aucune notification pour le moment.")
        );

        liste.setPrefHeight(250);

        fermer.setOnAction(e -> {
            popup.setVisible(false);
            popup.setManaged(false);
        });

        header.getChildren().addAll(
                titre,
                spacer,
                fermer
        );

        popup.getChildren().addAll(
                header,
                new Separator(),
                liste
        );

        return popup;
    }
}