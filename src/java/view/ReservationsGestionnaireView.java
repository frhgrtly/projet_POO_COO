package view;

import model.Reservation;
import service.ReservationService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

public class ReservationsGestionnaireView {

    private final Long gestionnaireId;
    private final ReservationService service = new ReservationService();
    private final ObservableList<ReservationService.ReservationGestionnaireItem> lignes =
            FXCollections.observableArrayList();

    private final DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ReservationsGestionnaireView(Long gestionnaireId) {
        if (gestionnaireId == null) throw new IllegalArgumentException("Gestionnaire obligatoire.");
        this.gestionnaireId = gestionnaireId;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        VBox content = new VBox(15);
        content.setPadding(new Insets(25));

        Label titre = new Label("Réservations de mes parkings");
        titre.getStyleClass().add("card-title");
        Label message = new Label();

        TableView<ReservationService.ReservationGestionnaireItem> table =
                new TableView<>(lignes);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ReservationService.ReservationGestionnaireItem, String> parking =
                new TableColumn<>("Parking");
        parking.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getNomParking()));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> place =
                new TableColumn<>("Place");
        place.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(d.getValue().getNumeroPlace())));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> id =
                new TableColumn<>("Réservation");
        id.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(d.getValue().getReservation().getId())));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> debut =
                new TableColumn<>("Début");
        debut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getReservation().getDateDebut().format(format)));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> fin =
                new TableColumn<>("Fin");
        fin.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getReservation().getDateFin().format(format)));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> montant =
                new TableColumn<>("Montant");
        montant.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.format("%.2f DT",
                                d.getValue().getReservation().getMontantEstime())));

        TableColumn<ReservationService.ReservationGestionnaireItem, String> statut =
                new TableColumn<>("Statut");
        statut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getReservation().getStatut()));

        table.getColumns().addAll(parking, place, id, debut, fin, montant, statut);

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger(message));

        content.getChildren().addAll(titre, actualiser, message, table);
        root.setCenter(content);
        charger(message);
        return root;
    }

    private void charger(Label message) {
        try {
            lignes.setAll(service.listerReservationsGestionnaire(gestionnaireId));
            message.setText(lignes.size() + " réservation(s) trouvée(s).");
        } catch (Exception ex) {
            message.setText("Chargement impossible : " + ex.getMessage());
        }
    }
}

