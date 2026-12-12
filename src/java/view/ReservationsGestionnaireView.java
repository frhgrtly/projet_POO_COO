package view;

import model.Reservation;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReservationsGestionnaireView {

    private final ObservableList<ReservationGestionnaireItem> reservations = FXCollections.observableArrayList();

    private FilteredList<ReservationGestionnaireItem> reservationsFiltrees;

    private TableView<ReservationGestionnaireItem> table;

    private TextField txtRecherche;
    private ComboBox<String> cmbStatut;

    private Label lblTotal;
    private Label lblConfirmees;
    private Label lblAnnulees;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Constructeur sans données
    public ReservationsGestionnaireView() {
        this(List.of());
    }

    // Constructeur avec les réservations
    public ReservationsGestionnaireView(
            List<ReservationGestionnaireItem> liste) {
        if (liste != null) {
            reservations.setAll(liste);
        }
    }

    public Parent getView() {

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        HBox navbar = new HBox(15);
        navbar.getStyleClass().add("top-navbar");
        navbar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN");
        brand.getStyleClass().add("navbar-brand");

        Label role = new Label("ESPACE GESTIONNAIRE");
        role.getStyleClass().add("role-badge");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Button btnActualiser = new Button("Actualiser");
        btnActualiser.getStyleClass().add("btn-nav");

        navbar.getChildren().addAll(brand, role, espace, btnActualiser);

        root.setTop(navbar);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setMaxWidth(1200);

        Label titre = new Label("Gestion des réservations");
        titre.getStyleClass().add("card-title");

        Label description = new Label("Consultez les réservations des places de vos parkings associés.");
        description.getStyleClass().add("hint-label");

        HBox statistiques = new HBox(15);

        lblTotal = new Label("0");
        lblConfirmees = new Label("0");
        lblAnnulees = new Label("0");

        statistiques.getChildren().addAll(
                creerCarte("Total des réservations", lblTotal, "kpi-green"),
                creerCarte("Confirmées", lblConfirmees, "kpi-green"),
                creerCarte("Annulées", lblAnnulees, "kpi-brown")
        );

        VBox card = new VBox(15);
        card.getStyleClass().add("content-card");

        Label titreTable = new Label("Liste des réservations");
        titreTable.getStyleClass().add("section-title");

        HBox filtres = new HBox(12);
        filtres.setAlignment(Pos.CENTER_LEFT);

        txtRecherche = new TextField();
        txtRecherche.setPromptText("Rechercher un parking ou une place...");
        txtRecherche.setPrefWidth(350);

        cmbStatut = new ComboBox<>();
        cmbStatut.getItems().addAll("Tous les statuts", Reservation.EN_ATTENTE, Reservation.CONFIRMEE, Reservation.ANNULEE);

        cmbStatut.setValue("Tous les statuts");
        cmbStatut.setPrefWidth(200);

        filtres.getChildren().addAll(new Label("Recherche :"), txtRecherche, new Label("Statut :"), cmbStatut);

        reservationsFiltrees = new FilteredList<>(reservations, p -> true);

        table = new TableView<>();
        table.setItems(reservationsFiltrees);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setPlaceholder(new Label("Aucune réservation à afficher."));

        TableColumn<ReservationGestionnaireItem, String> colParking = new TableColumn<>("Parking");

        colParking.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getNomParking())
        );

        TableColumn<ReservationGestionnaireItem, String> colPlace = new TableColumn<>("Place");

        colPlace.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getNumeroPlace()))
        );

        TableColumn<ReservationGestionnaireItem, String> colId = new TableColumn<>("N° réservation");

        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getReservation().getId()))
        );

        TableColumn<ReservationGestionnaireItem, String> colDebut = new TableColumn<>("Date de début");

        colDebut.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getReservation().getDateDebut().format(FORMAT_DATE))
        );

        TableColumn<ReservationGestionnaireItem, String> colFin = new TableColumn<>("Date de fin");

        colFin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getReservation().getDateFin().format(FORMAT_DATE))
        );

        TableColumn<ReservationGestionnaireItem, String> colMontant = new TableColumn<>("Montant estimé");

        colMontant.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.format("%.2f DT", data.getValue().getReservation().getMontantEstime()))
        );

        TableColumn<ReservationGestionnaireItem, String> colStatut = new TableColumn<>("Statut");

        colStatut.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getReservation().getStatut())
        );

        table.getColumns().addAll(
                colParking,
                colPlace,
                colId,
                colDebut,
                colFin,
                colMontant,
                colStatut
        );

        txtRecherche.textProperty().addListener(
                (observable, ancienneValeur, nouvelleValeur) -> appliquerFiltres()
        );

        cmbStatut.setOnAction(event -> appliquerFiltres());

        btnActualiser.setOnAction(event -> {
            table.refresh();
            actualiserStatistiques();
            appliquerFiltres();
        });

        card.getChildren().addAll(
                titreTable,
                new Separator(),
                filtres,
                table
        );

        content.getChildren().addAll(
                titre,
                description,
                statistiques,
                card
        );

        root.setCenter(content);

        actualiserStatistiques();

        return root;
    }

    // Création des cartes statistiques
    private VBox creerCarte(
            String titre,
            Label valeur,
            String style) {

        VBox carte = new VBox(8);
        carte.getStyleClass().addAll("kpi-card", style);

        Label lblTitre = new Label(titre);
        lblTitre.getStyleClass().add("kpi-title");

        valeur.getStyleClass().add("kpi-value");

        carte.getChildren().addAll(lblTitre, valeur);

        HBox.setHgrow(carte, Priority.ALWAYS);
        carte.setMaxWidth(Double.MAX_VALUE);

        return carte;
    }

    // Appliquer les filtres
    private void appliquerFiltres() {

        String recherche = txtRecherche.getText()
                .trim().toLowerCase();

        String statut = cmbStatut.getValue();

        reservationsFiltrees.setPredicate(item -> {

            boolean correspondRecherche = item.getNomParking().toLowerCase().contains(recherche) || String.valueOf(item.getNumeroPlace()).contains(recherche);

            boolean correspondStatut = statut.equals("Tous les statuts") || item.getReservation().getStatut().equals(statut);

            return correspondRecherche && correspondStatut;
        });
    }

    // Actualiser les statistiques
    private void actualiserStatistiques() {

        long total = reservations.size();

        long confirmees = reservations.stream()
                .filter(r -> Reservation.CONFIRMEE.equals(r.getReservation().getStatut())).count();

        long annulees = reservations.stream()
                .filter(r -> Reservation.ANNULEE.equals(r.getReservation().getStatut())).count();

        lblTotal.setText(String.valueOf(total));
        lblConfirmees.setText(String.valueOf(confirmees));
        lblAnnulees.setText(String.valueOf(annulees));
    }

    // Charger de nouvelles réservations
    public void chargerReservations(
            List<ReservationGestionnaireItem> liste) {

        reservations.setAll(liste);

        appliquerFiltres();
        actualiserStatistiques();

        table.refresh();
    }

    // Classe de présentation pour afficher les informations du parking et de la place avec la réservation.
    public static class ReservationGestionnaireItem {

        private final String nomParking;
        private final int numeroPlace;
        private final Reservation reservation;

        public ReservationGestionnaireItem(
                String nomParking,
                int numeroPlace,
                Reservation reservation) {

            this.nomParking = nomParking;
            this.numeroPlace = numeroPlace;
            this.reservation = reservation;
        }

        public String getNomParking() {
            return nomParking;
        }

        public int getNumeroPlace() {
            return numeroPlace;
        }

        public Reservation getReservation() {
            return reservation;
        }
    }
}