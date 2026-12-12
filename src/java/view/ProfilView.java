package view;

import model.Administrateur;
import model.Gestionnaire;
import model.Utilisateur;
import service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ProfilView {
    private final Utilisateur utilisateur;
    private final AuthService authService = AuthService.getInstance();

    public ProfilView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        // Top Navigation Bar
        HBox topBar = creerBarreNavigation();
        root.setTop(topBar);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setMaxWidth(650);
        content.setAlignment(Pos.TOP_LEFT);

        VBox card = new VBox(15);
        card.getStyleClass().add("content-card");

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Mon Profil");
        title.getStyleClass().add("card-title");

        Label roleBadge = new Label(utilisateur.getRole());
        roleBadge.getStyleClass().add("role-badge");
        headerRow.getChildren().addAll(title, roleBadge);

        TextField txtNom = new TextField(utilisateur.getNom());
        TextField txtEmail = new TextField(utilisateur.getEmail());
        PasswordField txtNewPass = new PasswordField();
        txtNewPass.setPromptText("Laisser vide pour conserver l'ancien mot de passe");

        Label lblFeedback = new Label();
        lblFeedback.getStyleClass().add("success-label");

        Button btnSave = new Button("Enregistrer les modifications");
        btnSave.getStyleClass().add("btn-primary");

        btnSave.setOnAction(e -> {
            try {
                authService.mettreAJourProfil(utilisateur, txtNom.getText(), txtEmail.getText(), txtNewPass.getText());
                lblFeedback.getStyleClass().setAll("success-label");
                lblFeedback.setText("Profil mis à jour avec succès !");
                txtNewPass.clear();
            } catch (Exception ex) {
                lblFeedback.getStyleClass().setAll("error-label");
                lblFeedback.setText(ex.getMessage());
            }
        });

        card.getChildren().addAll(
                headerRow,
                new Separator(),
                new Label("Nom complet"), txtNom,
                new Label("Adresse e-mail"), txtEmail,
                new Label("Nouveau mot de passe (optionnel)"), txtNewPass,
                lblFeedback,
                btnSave
        );

        // Notifications section (Notifiable interface)
        VBox notifCard = new VBox(10);
        notifCard.getStyleClass().add("content-card");
        Label notifTitle = new Label("Notifications récentes (" + utilisateur.getNotifications().size() + ")");
        notifTitle.getStyleClass().add("section-title");
        ListView<String> notifList = new ListView<>();
        notifList.getItems().addAll(utilisateur.getNotifications());
        notifList.setPrefHeight(130);
        notifCard.getChildren().addAll(notifTitle, notifList);

        content.getChildren().addAll(card, notifCard);

        StackPane center = new StackPane(content);
        root.setCenter(center);
        return root;
    }

    private HBox creerBarreNavigation() {
        HBox bar = new HBox(15);
        bar.getStyleClass().add("top-navbar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN");
        brand.getStyleClass().add("navbar-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnDashboard = new Button("Espace principal");
        btnDashboard.getStyleClass().add("btn-nav");
        btnDashboard.setOnAction(e -> {
            if (utilisateur instanceof Administrateur) {
                MainApp.changerVue(new AdminView((Administrateur) utilisateur).getView());
            } else if (utilisateur instanceof Gestionnaire) {
                MainApp.changerVue(new GestionParkingsView((Gestionnaire) utilisateur).getView());
            }
        });

        Button btnLogout = new Button("Déconnexion");
        btnLogout.getStyleClass().add("btn-brown");
        btnLogout.setOnAction(e -> {
            authService.deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        bar.getChildren().addAll(brand, spacer, btnDashboard, btnLogout);
        return bar;
    }
}
