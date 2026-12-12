package view;

import model.Reservation;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class MesReservationsView {

    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();

    private final Consumer<Reservation> actionAnnulation;

    private TableView<Reservation> table;
    private Label lblTotal;
    private Label lblConfirmees;
    private Label lblAnnulees;
    private Label lblMessage;

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Constructeur sans données
    public MesReservationsView() {
        this(List.of(), null);
    }

    // Constructeur avec les réservations du conducteur
    public MesReservationsView(
            List<Reservation> reservations,
            Consumer<Reservation> actionAnnulation) {

        if (reservations != null) {
            this.reservations.setAll(reservations);
        }
        this.actionAnnulation = actionAnnulation;
    }

    public Parent getView() {

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        HBox navbar = new HBox(15);
        navbar.getStyleClass().add("top-navbar");
        navbar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN");
        brand.getStyleClass().add("navbar-brand");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Button btnActualiser = new Button("Actualiser");
        btnActualiser.getStyleClass().add("btn-nav");

        navbar.getChildren().addAll(brand, espace, btnActualiser);

        root.setTop(navbar);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setMaxWidth(1150);

        Label titre = new Label("Mes réservations");
        titre.getStyleClass().add("card-title");

        Label description = new Label("Consultez et gérez vos réservations de stationnement.");
        description.getStyleClass().add("hint-label");

        HBox statistiques = new HBox(15);

        lblTotal = new Label("0");
        lblConfirmees = new Label("0");
        lblAnnulees = new Label("0");

        VBox carteTotal = creerCarteStatistique("Total des réservations", lblTotal, "kpi-green");

        VBox carteConfirmees = creerCarteStatistique("Réservations confirmées", lblConfirmees, "kpi-green");

        VBox carteAnnulees = creerCarteStatistique("Réservations annulées", lblAnnulees, "kpi-brown");

        statistiques.getChildren().addAll(carteTotal, carteConfirmees, carteAnnulees);

        VBox card = new VBox(15);
        card.getStyleClass().add("content-card");

        Label titreTable = new Label("Historique de mes réservations");
        titreTable.getStyleClass().add("section-title");

        table = new TableView<>();
        table.setItems(reservations);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucune réservation à afficher."));

        TableColumn<Reservation, String> colId = new TableColumn<>("N°");

        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getId())));

        TableColumn<Reservation, String> colDebut =
                new TableColumn<>("Date de début");

        colDebut.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateDebut().format(FORMAT_DATE)));

        TableColumn<Reservation, String> colFin =
                new TableColumn<>("Date de fin");

        colFin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateFin().format(FORMAT_DATE)));

        TableColumn<Reservation, String> colMontant =
                new TableColumn<>("Montant estimé");

        colMontant.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.format("%.2f DT", data.getValue().getMontantEstime())));

        TableColumn<Reservation, String> colStatut =
                new TableColumn<>("Statut");

        colStatut.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatut()));

        // Colonne pour annuler une réservation
        TableColumn<Reservation, Void> colAction = new TableColumn<>("Action");

        colAction.setCellFactory(column -> new TableCell<>() {

            private final Button btnAnnuler =
                    new Button("Annuler");

            {
                btnAnnuler.getStyleClass().add("btn-brown");
                btnAnnuler.setOnAction(event -> {Reservation reservation = getTableView().getItems().get(getIndex());
                    annulerReservation(reservation);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Reservation reservation = getTableView().getItems().get(getIndex());
                    btnAnnuler.setDisable(!Reservation.CONFIRMEE.equals(reservation.getStatut()));
                    setGraphic(btnAnnuler);
                }
            }
        });

        table.getColumns().addAll(colId, colDebut, colFin, colMontant, colStatut, colAction);

        lblMessage = new Label();
        lblMessage.getStyleClass().add("hint-label");

        card.getChildren().addAll(titreTable, new Separator(), table, lblMessage);

        btnActualiser.setOnAction(event -> actualiserTableau());

        content.getChildren().addAll(titre, description, statistiques, card);
        root.setCenter(content);
        actualiserStatistiques();
        return root;
    }

    // Création d'une carte statistique
    private VBox creerCarteStatistique(String titre, Label valeur, String style) {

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

    // Actualiser les statistiques
    private void actualiserStatistiques() {

        long total = reservations.size();

        long confirmees = reservations.stream().filter(r -> Reservation.CONFIRMEE.equals(r.getStatut())).count();

        long annulees = reservations.stream().filter(r -> Reservation.ANNULEE.equals(r.getStatut())).count();

        lblTotal.setText(String.valueOf(total));
        lblConfirmees.setText(String.valueOf(confirmees));
        lblAnnulees.setText(String.valueOf(annulees));
    }

    // Actualiser le tableau
    private void actualiserTableau() {
        table.refresh();
        actualiserStatistiques();

        lblMessage.setText("Tableau actualisé.");
    }

    // Annuler une réservation
    private void annulerReservation(Reservation reservation) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Annulation");
        confirmation.setHeaderText("Annuler cette réservation ?");
        confirmation.setContentText("Voulez-vous vraiment annuler cette réservation ?");

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {
                    if (actionAnnulation != null) {
                        actionAnnulation.accept(reservation);
                    } else {
                        reservation.annuler(); // Mise à jour locale uniquement.
                    }

                    table.refresh();
                    actualiserStatistiques();

                    lblMessage.setText("Réservation annulée.");

                } catch (RuntimeException e) {

                    Alert erreur = new Alert(Alert.AlertType.ERROR);
                    erreur.setTitle("Erreur");
                    erreur.setHeaderText("Annulation impossible");
                    erreur.setContentText(e.getMessage());
                    erreur.showAndWait();
                }
            }
        });
    }

    // Permet de charger de nouvelles réservations
    public void chargerReservations(List<Reservation> liste) {

        reservations.setAll(liste);
        table.refresh();
        actualiserStatistiques();
    }
}