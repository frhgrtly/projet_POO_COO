package view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Parking;
import model.Tarif;
import service.ClassementService;
import service.ClassementService.CritereClassement;
import service.RechercheService;

public class RechercheParkingsView {

    private final List<Parking> tousLesParkings;
    private final Map<Long, Tarif> tarifsParParking;
    private final RechercheService rechercheService;
    private final ClassementService classementService;

    private final ObservableList<Parking> donneesTable = FXCollections.observableArrayList();
    private TableView<Parking> tableParkings;

    private TextField champRecherche;
    private ComboBox<String> comboType;
    private TextField champPrixMax;
    private CheckBox checkDisponibles;
    private CheckBox checkReservables;
    private ComboBox<CritereClassement> comboTri;
    private Label labelCompteur;

    public RechercheParkingsView(List<Parking> parkings,
                                 Map<Long, Tarif> tarifsParParking,
                                 RechercheService rechercheService,
                                 ClassementService classementService) {
        this.tousLesParkings = parkings;
        this.tarifsParParking = tarifsParParking;
        this.rechercheService = rechercheService;
        this.classementService = classementService;
    }

    public Parent getView(Runnable onOuvrirComparaison, Runnable onOuvrirEcoScore) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f4f7f5;");


        Label titre = new Label("PARKGREEN — Recherche et classement des parkings");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label sousTitre = new Label("Filtrez par ville, quartier, type, tarif et disponibilité (distances estimatives).");
        sousTitre.setStyle("-fx-text-fill: #495057;");

        VBox header = new VBox(4, titre, sousTitre);
        header.setPadding(new Insets(0, 0, 14, 0));
        root.setTop(header);


        champRecherche = new TextField();
        champRecherche.setPromptText("Ville, quartier ou nom...");
        champRecherche.setPrefWidth(200);

        comboType = new ComboBox<>();
        comboType.getItems().addAll("Tous", Parking.PUBLIC, Parking.PRIVE);
        comboType.setValue("Tous");

        champPrixMax = new TextField();
        champPrixMax.setPromptText("Prix max (DT/h)");
        champPrixMax.setPrefWidth(120);

        checkDisponibles = new CheckBox("Places libres");
        checkReservables = new CheckBox("Réservables");

        comboTri = new ComboBox<>();
        comboTri.getItems().addAll(CritereClassement.values());
        comboTri.setValue(CritereClassement.SCORE_RECOMMANDATION_DESC);

        Button btnRechercher = new Button("Appliquer");
        btnRechercher.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRechercher.setOnAction(e -> actualiserResultats());

        Button btnReinitialiser = new Button("Réinitialiser");
        btnReinitialiser.setOnAction(e -> reinitialiserFiltres());

        HBox ligneFiltres1 = new HBox(10,
                new Label("Lieu :"), champRecherche,
                new Label("Type :"), comboType,
                new Label("Tarif max :"), champPrixMax,
                checkDisponibles, checkReservables
        );
        ligneFiltres1.setAlignment(Pos.CENTER_LEFT);

        HBox ligneFiltres2 = new HBox(10,
                new Label("Trier par :"), comboTri,
                btnRechercher, btnReinitialiser
        );
        ligneFiltres2.setAlignment(Pos.CENTER_LEFT);

        VBox zoneFiltres = new VBox(10, ligneFiltres1, ligneFiltres2);
        zoneFiltres.setPadding(new Insets(12));
        zoneFiltres.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #d8e2dc; -fx-border-radius: 8;");


        creerTableau();

        labelCompteur = new Label();
        labelCompteur.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d6a4f;");

        VBox centre = new VBox(10, zoneFiltres, labelCompteur, tableParkings);
        root.setCenter(centre);


        Button btnComparer = new Button("Comparer la sélection (2 à 3)");
        btnComparer.setStyle("-fx-background-color: #1b4332; -fx-text-fill: white; -fx-font-weight: bold;");
        if (onOuvrirComparaison != null) {
            btnComparer.setOnAction(e -> onOuvrirComparaison.run());
        }

        Button btnEcoScore = new Button("Consulter mon EcoScore");
        btnEcoScore.setStyle("-fx-background-color: #40916c; -fx-text-fill: white; -fx-font-weight: bold;");
        if (onOuvrirEcoScore != null) {
            btnEcoScore.setOnAction(e -> onOuvrirEcoScore.run());
        }

        HBox footer = new HBox(12, btnComparer, btnEcoScore);
        footer.setPadding(new Insets(14, 0, 0, 0));
        footer.setAlignment(Pos.CENTER_RIGHT);
        root.setBottom(footer);

        actualiserResultats();
        return root;
    }

    private void creerTableau() {
        tableParkings = new TableView<>(donneesTable);
        tableParkings.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tableParkings.setPrefHeight(360);

        TableColumn<Parking, String> colNom = new TableColumn<>("Parking");
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colNom.setPrefWidth(170);

        TableColumn<Parking, String> colLieu = new TableColumn<>("Ville / Quartier");
        colLieu.setCellValueFactory(c -> {
            Parking p = c.getValue();
            String q = (p.getQuartier() != null) ? " - " + p.getQuartier() : "";
            return new SimpleStringProperty(p.getVille() + q);
        });
        colLieu.setPrefWidth(170);

        TableColumn<Parking, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        colType.setPrefWidth(90);

        TableColumn<Parking, String> colTarif = new TableColumn<>("Tarif");
        colTarif.setCellValueFactory(c -> {
            Tarif t = tarifsParParking.get(c.getValue().getId());
            return new SimpleStringProperty(t != null ? t.toString() : "Non renseigné");
        });
        colTarif.setPrefWidth(150);

        TableColumn<Parking, String> colDistance = new TableColumn<>("Distance (est.)");
        colDistance.setCellValueFactory(c -> new SimpleStringProperty(
                classementService.getDistanceEstimeeKm(c.getValue()) + " km"));
        colDistance.setPrefWidth(110);

        TableColumn<Parking, String> colDispo = new TableColumn<>("Places libres");
        colDispo.setCellValueFactory(c -> {
            Parking p = c.getValue();
            int libres = rechercheService.compterPlacesDisponibles(p);
            return new SimpleStringProperty(libres + " / " + p.getPlaces().size());
        });
        colDispo.setPrefWidth(100);

        TableColumn<Parking, String> colScore = new TableColumn<>("Score Reco.");
        colScore.setCellValueFactory(c -> {
            Parking p = c.getValue();
            double score = classementService.calculerScoreRecommandation(
                    p, tarifsParParking.get(p.getId()), null, null, 10.0, 10.0, 20);
            return new SimpleStringProperty(score + " / 100");
        });
        colScore.setPrefWidth(100);

        tableParkings.getColumns().addAll(colNom, colLieu, colType, colTarif, colDistance, colDispo, colScore);
    }

    public void actualiserResultats() {
        Double prixMax = null;
        String textePrix = champPrixMax.getText();
        if (textePrix != null && !textePrix.isBlank()) {
            try {
                prixMax = Double.parseDouble(textePrix.trim().replace(",", "."));
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Veuillez saisir un montant numérique valide pour le prix max.");
                alert.showAndWait();
                return;
            }
        }

        List<Parking> filtres = rechercheService.rechercherParkings(
                tousLesParkings,
                tarifsParParking,
                champRecherche.getText(),
                comboType.getValue(),
                prixMax,
                null,
                null,
                checkDisponibles.isSelected(),
                checkReservables.isSelected(),
                true
        );

        List<Parking> classes = classementService.classerParkings(
                filtres, tarifsParParking, null, null, comboTri.getValue()
        );

        donneesTable.setAll(classes);
        labelCompteur.setText(classes.size() + " parking(s) trouvé(s) (Maintenez Ctrl pour sélectionner plusieurs parkings à comparer)");
    }

    private void reinitialiserFiltres() {
        champRecherche.clear();
        comboType.setValue("Tous");
        champPrixMax.clear();
        checkDisponibles.setSelected(false);
        checkReservables.setSelected(false);
        comboTri.setValue(CritereClassement.SCORE_RECOMMANDATION_DESC);
        actualiserResultats();
    }

    public List<Parking> getParkingsSelectionnes() {
        return new ArrayList<>(tableParkings.getSelectionModel().getSelectedItems());
    }
}
