package view;

import model.Conducteur;
import service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class InscriptionView {
    private final AuthService authService = AuthService.getInstance();

    public Parent getView() {
        StackPane root = new StackPane();
        root.getStyleClass().add("app-background");
        root.setPadding(new Insets(30));

        VBox card = new VBox(14);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(450);

        Label title = new Label("Créer un compte Conducteur");
        title.getStyleClass().add("card-title");

        Label subtitle = new Label("Rejoignez PARKGREEN pour rechercher et réserver des places durables.");
        subtitle.getStyleClass().add("hint-label");
        subtitle.setWrapText(true);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom complet (ex: Amine Ben Ali)");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Adresse e-mail");

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Mot de passe (min. 4 caractères)");

        PasswordField txtConfirm = new PasswordField();
        txtConfirm.setPromptText("Confirmer le mot de passe");

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("error-label");
        lblMessage.setWrapText(true);

        Button btnValider = new Button("Créer mon compte");
        btnValider.getStyleClass().add("btn-primary");
        btnValider.setMaxWidth(Double.MAX_VALUE);

        Hyperlink linkRetour = new Hyperlink("← Retour à la connexion");
        linkRetour.getStyleClass().add("eco-link");

        btnValider.setOnAction(e -> {
            try {
                Conducteur c = authService.inscrireConducteur(
                        txtNom.getText(), txtEmail.getText(), txtPass.getText(), txtConfirm.getText()
                );
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Compte créé avec succès pour " + c.getNom() + " !");
                alert.showAndWait();
                MainApp.changerVue(new ConnexionView().getView());
            } catch (Exception ex) {
                lblMessage.setText(ex.getMessage());
            }
        });

        linkRetour.setOnAction(e -> MainApp.changerVue(new ConnexionView().getView()));

        card.getChildren().addAll(
                title, subtitle,
                new Label("Nom complet"), txtNom,
                new Label("Adresse e-mail"), txtEmail,
                new Label("Mot de passe"), txtPass,
                new Label("Confirmation du mot de passe"), txtConfirm,
                lblMessage, btnValider, linkRetour
        );

        root.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        return root;
    }
}
