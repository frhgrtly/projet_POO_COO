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

public class MesReservationsView {

    private final Long conducteurId;
    private final ReservationService service = new ReservationService();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public MesReservationsView(Long conducteurId) {
        if (conducteurId == null) throw new IllegalArgumentException("Conducteur obligatoire.");
        this.conducteurId = conducteurId;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        VBox content = new VBox(15);
        content.setPadding(new Insets(25));

        Label title = new Label("Mes réservations");
        title.getStyleClass().add("card-title");

        Label message = new Label();

        TableView<Reservation> table = new TableView<>(reservations);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Reservation, String> colId = new TableColumn<>("N°");
        colId.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getId())));

        TableColumn<Reservation, String> colDebut = new TableColumn<>("Début");
        colDebut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getDateDebut().format(format)));

        TableColumn<Reservation, String> colFin = new TableColumn<>("Fin");
        colFin.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getDateFin().format(format)));

        TableColumn<Reservation, String> colMontant = new TableColumn<>("Montant");
        colMontant.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(String.format("%.2f DT", d.getValue().getMontantEstime())));

        TableColumn<Reservation, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getStatut()));

        TableColumn<Reservation, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Annuler");
            {
                btn.setOnAction(e -> {
                    Reservation r = getTableView().getItems().get(getIndex());
                    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmation.setTitle("Annuler la réservation");
                    confirmation.setHeaderText("Confirmer l'annulation ?");
                    confirmation.setContentText("Réservation n° " + r.getId());

                    confirmation.showAndWait().ifPresent(rep -> {
                        if (rep == ButtonType.OK) {
                            try {
                                service.annulerReservation(r.getId(), conducteurId);
                                charger(message);
                            } catch (Exception ex) {
                                message.setText("Annulation impossible : " + ex.getMessage());
                            }
                        }
                    });
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(colId, colDebut, colFin, colMontant, colStatut, colAction);

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger(message));

        content.getChildren().addAll(title, actualiser, message, table);
        root.setCenter(content);

        charger(message);
        return root;
    }

    private void charger(Label message) {
        try {
            reservations.setAll(service.listerReservationsConducteur(conducteurId));
            message.setText(reservations.size() + " réservation(s).");
        } catch (Exception ex) {
            message.setText("Chargement impossible : " + ex.getMessage());
        }
    }
}
