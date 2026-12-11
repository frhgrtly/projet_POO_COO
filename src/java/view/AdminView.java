package view;

import model.Administrateur;
import model.Utilisateur;
import service.AuthService;
import service.AuthService.ParkingValidationItem;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminView {
    private final Administrateur admin;
    private final AuthService authService = AuthService.getInstance();

    public AdminView(Administrateur admin) {
        this.admin = admin;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        // Top Navigation Bar
        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-navbar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN — Administration");
        brand.getStyleClass().add("navbar-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnProfil = new Button("Mon Profil (" + admin.getNom() + ")");
        btnProfil.getStyleClass().add("btn-nav");
        btnProfil.setOnAction(e -> MainApp.changerVue(new ProfilView(admin).getView()));

        Button btnLogout = new Button("Déconnexion");
        btnLogout.getStyleClass().add("btn-brown");
        btnLogout.setOnAction(e -> {
            authService.deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        topBar.getChildren().addAll(brand, spacer, btnProfil, btnLogout);
        root.setTop(topBar);

        // Tabs for the 3 Admin Responsibilities (BF11 & BF12)
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getStyleClass().add("eco-tab-pane");

        Tab tabSupervision = new Tab("Supervision Plateforme", creerOngletSupervision());
        Tab tabValidation = new Tab("Validation des Parkings", creerOngletValidationParkings());
        Tab tabComptes = new Tab("Gestion des Comptes", creerOngletGestionComptes());

        tabPane.getTabs().addAll(tabSupervision, tabValidation, tabComptes);
        root.setCenter(tabPane);

        return root;
    }

    private VBox creerOngletSupervision() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(25));

        Label heading = new Label("Supervision Générale de la Plateforme");
        heading.getStyleClass().add("card-title");

        long totalUsers = authService.getTousLesUtilisateurs().size();
        long activeUsers = authService.getTousLesUtilisateurs().stream().filter(Utilisateur::isActif).count();
        long pendingParkings = authService.getParkingsSoumis().stream()
                .filter(p -> "EN_ATTENTE".equals(p.getStatut())).count();

        HBox kpiRow = new HBox(20);
        kpiRow.getChildren().addAll(
                creerKpiCard("Utilisateurs inscrits", String.valueOf(totalUsers), "kpi-green"),
                creerKpiCard("Comptes actifs", String.valueOf(activeUsers), "kpi-green"),
                creerKpiCard("Parkings en attente", String.valueOf(pendingParkings), "kpi-brown")
        );

        Label info = new Label("Système opérationnel • Contrôle des rôles actif • Journalisation des validations activée.");
        info.getStyleClass().add("hint-label");

        box.getChildren().addAll(heading, kpiRow, info);
        return box;
    }

    private VBox creerKpiCard(String titre, String valeur, String styleClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("kpi-card", styleClass);
        card.setPrefWidth(240);
        Label lblVal = new Label(valeur);
        lblVal.getStyleClass().add("kpi-value");
        Label lblTitle = new Label(titre);
        lblTitle.getStyleClass().add("kpi-title");
        card.getChildren().addAll(lblVal, lblTitle);
        return card;
    }

    private VBox creerOngletValidationParkings() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(25));

        Label heading = new Label("Fiches de Parkings Soumises à Validation (RG05)");
        heading.getStyleClass().add("card-title");

        TableView<ParkingValidationItem> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(authService.getParkingsSoumis()));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ParkingValidationItem, String> colNom = new TableColumn<>("Nom du Parking");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));

        TableColumn<ParkingValidationItem, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType()));

        TableColumn<ParkingValidationItem, String> colLieu = new TableColumn<>("Ville / Quartier");
        colLieu.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVilleQuartier()));

        TableColumn<ParkingValidationItem, String> colGest = new TableColumn<>("Gestionnaire");
        colGest.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGestionnaireEmail()));

        TableColumn<ParkingValidationItem, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut()));

        table.getColumns().addAll(colNom, colType, colLieu, colGest, colStatut);

        HBox actions = new HBox(12);
        Button btnValider = new Button("Valider la fiche");
        btnValider.getStyleClass().add("btn-primary");

        Button btnRefuser = new Button("Refuser la fiche");
        btnRefuser.getStyleClass().add("btn-brown");

        btnValider.setOnAction(e -> {
            ParkingValidationItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                admin.validerParking(selected.getId(), true);
                selected.setStatut("VALIDE");
                table.refresh();
            }
        });

        btnRefuser.setOnAction(e -> {
            ParkingValidationItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                admin.validerParking(selected.getId(), false);
                selected.setStatut("REFUSE");
                table.refresh();
            }
        });

        actions.getChildren().addAll(btnValider, btnRefuser);
        box.getChildren().addAll(heading, table, actions);
        return box;
    }

    private VBox creerOngletGestionComptes() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(25));

        Label heading = new Label("Gestion des Comptes Utilisateurs (BF12)");
        heading.getStyleClass().add("card-title");

        TableView<Utilisateur> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(authService.getTousLesUtilisateurs()));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Utilisateur, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));

        TableColumn<Utilisateur, String> colEmail = new TableColumn<>("E-mail");
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<Utilisateur, String> colRole = new TableColumn<>("Rôle");
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole()));

        TableColumn<Utilisateur, String> colEtat = new TableColumn<>("État du compte");
        colEtat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isActif() ? "ACTIF" : "SUSPENDU"));

        table.getColumns().addAll(colNom, colEmail, colRole, colEtat);

        Button btnToggle = new Button("Activer / Suspendre le compte sélectionné");
        btnToggle.getStyleClass().add("btn-brown");

        btnToggle.setOnAction(e -> {
            Utilisateur selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.getId().equals(admin.getId())) {
                admin.gererComptes(selected, !selected.isActif());
                table.refresh();
            }
        });

        box.getChildren().addAll(heading, table, btnToggle);
        return box;
    }
}
