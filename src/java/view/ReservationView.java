package view;

import model.Parking;
import model.Place;
import model.Reservation;
import service.ParkingService;
import service.ReservationService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ReservationView {

    private final Long conducteurId;
    private final ParkingService parkingService = new ParkingService();
    private final ReservationService reservationService = new ReservationService();

    public ReservationView(Long conducteurId) {
        if (conducteurId == null) throw new IllegalArgumentException("Conducteur obligatoire.");
        this.conducteurId = conducteurId;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");

        VBox content = new VBox(16);
        content.setPadding(new Insets(28));
        content.setMaxWidth(760);
        content.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Nouvelle réservation");
        title.getStyleClass().add("card-title");

        Label description = new Label(
                "Choisissez une ville, un parking, une place et votre créneau.");
        description.getStyleClass().add("hint-label");

        VBox card = new VBox(14);
        card.getStyleClass().add("content-card");

        ComboBox<String> cmbVille = new ComboBox<>();
        cmbVille.setPromptText("Choisir une ville");
        cmbVille.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Parking> cmbParking = new ComboBox<>();
        cmbParking.setPromptText("Choisir un parking");
        cmbParking.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Place> cmbPlace = new ComboBox<>();
        cmbPlace.setPromptText("Choisir une place disponible");
        cmbPlace.setMaxWidth(Double.MAX_VALUE);

        DatePicker dateDebut = new DatePicker();
        DatePicker dateFin = new DatePicker();
        TextField heureDebut = new TextField();
        TextField heureFin = new TextField();
        heureDebut.setPromptText("08:30");
        heureFin.setPromptText("10:30");

        Label adresse = new Label("Adresse : —");
        Label horaires = new Label("Horaires : —");
        Label message = new Label();
        message.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        form.add(new Label("Ville"), 0, 0);
        form.add(cmbVille, 1, 0);
        form.add(new Label("Parking"), 0, 1);
        form.add(cmbParking, 1, 1);
        form.add(adresse, 1, 2);
        form.add(horaires, 1, 3);
        form.add(new Label("Place"), 0, 4);
        form.add(cmbPlace, 1, 4);
        form.add(new Label("Date de début"), 0, 5);
        form.add(dateDebut, 1, 5);
        form.add(new Label("Heure de début"), 0, 6);
        form.add(heureDebut, 1, 6);
        form.add(new Label("Date de fin"), 0, 7);
        form.add(dateFin, 1, 7);
        form.add(new Label("Heure de fin"), 0, 8);
        form.add(heureFin, 1, 8);

        // Configuration des colonnes du formulaire
        ColumnConstraints colonneLabels = new ColumnConstraints();
        colonneLabels.setMinWidth(130);

        ColumnConstraints colonneChamps = new ColumnConstraints();
        colonneChamps.setHgrow(Priority.ALWAYS);
        colonneChamps.setFillWidth(true);

        form.getColumnConstraints().addAll(colonneLabels, colonneChamps);

        Button confirmer = new Button("Confirmer la réservation");
        confirmer.getStyleClass().add("btn-primary");
        confirmer.setMaxWidth(Double.MAX_VALUE);

        // Chargement initial des villes.
        try {
            cmbVille.getItems().setAll(parkingService.listerVillesPubliques());
        } catch (Exception ex) {
            message.setText("Impossible de charger les villes : " + ex.getMessage());
        }

        // Ville choisie -> parkings de cette ville.
        cmbVille.setOnAction(e -> {
            cmbParking.getItems().clear();
            cmbPlace.getItems().clear();
            adresse.setText("Adresse : —");
            horaires.setText("Horaires : —");
            if (cmbVille.getValue() == null) return;

            try {
                cmbParking.getItems().setAll(
                        parkingService.rechercherParkingsPublics(cmbVille.getValue()));
            } catch (Exception ex) {
                message.setText("Erreur de chargement des parkings : " + ex.getMessage());
            }
        });

        // Parking choisi -> places réservables de ce parking.
        cmbParking.setOnAction(e -> {
            cmbPlace.getItems().clear();
            Parking parking = cmbParking.getValue();
            if (parking == null) return;

            adresse.setText("Adresse : " + parking.getAdresse()
                    + (parking.getQuartier() == null ? "" : ", " + parking.getQuartier()));
            horaires.setText("Horaires : " + parking.getHoraires());

            try {
                cmbPlace.getItems().setAll(
                        parkingService.listerPlacesReservables(parking.getId()));
            } catch (Exception ex) {
                message.setText("Erreur de chargement des places : " + ex.getMessage());
            }
        });

        confirmer.setOnAction(e -> {
            try {
                Parking parking = cmbParking.getValue();
                Place place = cmbPlace.getValue();

                if (parking == null || place == null) {
                    throw new IllegalArgumentException("Choisissez un parking et une place.");
                }
                if (dateDebut.getValue() == null || dateFin.getValue() == null) {
                    throw new IllegalArgumentException("Choisissez les deux dates.");
                }

                LocalTime debutHeure = LocalTime.parse(heureDebut.getText().trim());
                LocalTime finHeure = LocalTime.parse(heureFin.getText().trim());
                LocalDateTime debut = LocalDateTime.of(dateDebut.getValue(), debutHeure);
                LocalDateTime fin = LocalDateTime.of(dateFin.getValue(), finHeure);

                if (!debut.isAfter(LocalDateTime.now())) {
                    throw new IllegalArgumentException("La réservation doit commencer dans le futur.");
                }
                if (!debut.isBefore(fin)) {
                    throw new IllegalArgumentException("La fin doit être après le début.");
                }

                Reservation reservation = reservationService.reserver(
                        conducteurId, place.getId(), debut, fin);

                message.setText("Réservation confirmée ! N° "
                        + reservation.getId() + " — "
                        + String.format("%.2f DT", reservation.getMontantEstime()));

                cmbPlace.getItems().clear();
                cmbPlace.getItems().setAll(
                        parkingService.listerPlacesReservables(parking.getId()));

            } catch (Exception ex) {
                message.setText("Réservation impossible : " + ex.getMessage());
            }
        });

        card.getChildren().addAll(
                new Label("Détails de la réservation"),
                new Separator(), form, confirmer, message
        );
        content.getChildren().addAll(title, description, card);
        root.setCenter(content);
        return root;
    }
}

