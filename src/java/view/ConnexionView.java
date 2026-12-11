package view;

import model.Utilisateur;
import service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ConnexionView {
    private final AuthService authService = AuthService.getInstance();

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        // Left decorative eco-panel (Brown & Forest Green)
        VBox brandPane = new VBox(16);
        brandPane.getStyleClass().add("brand-side-panel");
        brandPane.setAlignment(Pos.CENTER_LEFT);
        brandPane.setPrefWidth(400);

        Label logo = new Label("PARKGREEN");
        logo.getStyleClass().add("brand-title");
        Label slogan = new Label("Smart Parking. Greener Cities.");
        slogan.getStyleClass().add("brand-subtitle");
        Label desc = new Label("Réduisez votre temps de recherche, limitez les émissions de CO₂ et stationnez sereinement.");
        desc.setWrapText(true);
        desc.getStyleClass().add("brand-description");

        brandPane.getChildren().addAll(logo, slogan, new Separator(), desc);

        // Right login form card
        VBox card = new VBox(16);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Connexion");
        title.getStyleClass().add("card-title");

        Label lblEmail = new Label("Adresse e-mail");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("exemple@parkgreen.tn");

        Label lblPass = new Label("Mot de passe");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("••••••••");

        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("error-label");
        lblErreur.setWrapText(true);

        Button btnConnexion = new Button("Se connecter");
        btnConnexion.getStyleClass().add("btn-primary");
        btnConnexion.setMaxWidth(Double.MAX_VALUE);

        Hyperlink linkInscription = new Hyperlink("Pas encore de compte ? S'inscrire en tant que conducteur");
        linkInscription.getStyleClass().add("eco-link");

        btnConnexion.setOnAction(e -> {
            try {
                // Polymorphism: authentifier() returns Utilisateur, getEcranAccueil() opens role-specific screen
                Utilisateur user = authService.authentifier(txtEmail.getText(), txtPass.getText());
                MainApp.changerVue(user.getEcranAccueil());
            } catch (Exception ex) {
                lblErreur.setText(ex.getMessage());
            }
        });

        linkInscription.setOnAction(e -> MainApp.changerVue(new InscriptionView().getView()));

        card.getChildren().addAll(title, lblEmail, txtEmail, lblPass, txtPass, lblErreur, btnConnexion, linkInscription);

        StackPane centerWrapper = new StackPane(card);
        centerWrapper.setPadding(new Insets(30));

        root.setLeft(brandPane);
        root.setCenter(centerWrapper);
        return root;
    }
}
