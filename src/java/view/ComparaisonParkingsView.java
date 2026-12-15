package view;

import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Parking;
import model.Tarif;
import service.ClassementService;
import service.RechercheService;

public class ComparaisonParkingsView {

    private final List<Parking> parkingsAComparer;
    private final Map<Long, Tarif> tarifsParParking;
    private final RechercheService rechercheService;
    private final ClassementService classementService;

    public ComparaisonParkingsView(List<Parking> parkingsAComparer,
                                   Map<Long, Tarif> tarifsParParking,
                                   RechercheService rechercheService,
                                   ClassementService classementService) {
        this.parkingsAComparer = parkingsAComparer;
        this.tarifsParParking = tarifsParParking;
        this.rechercheService = rechercheService;
        this.classementService = classementService;
    }

    public Parent getView(Runnable onRetour) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f4f7f5;");

        Label titre = new Label("PARKGREEN — Comparaison des parkings");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label note = new Label("Confrontation des tarifs, distances estimatives, disponibilités et scores de recommandation.");
        note.setStyle("-fx-text-fill: #495057;");

        VBox header = new VBox(4, titre, note);
        header.setPadding(new Insets(0, 0, 16, 0));
        root.setTop(header);

        HBox cartesContainer = new HBox(16);
        cartesContainer.setAlignment(Pos.TOP_CENTER);

        if (parkingsAComparer == null || parkingsAComparer.size() < 2) {
            Label msg = new Label("Sélectionnez au moins 2 parkings dans l'écran de recherche pour les comparer.");
            msg.setStyle("-fx-font-size: 14px; -fx-text-fill: #b00020;");
            cartesContainer.getChildren().add(msg);
        } else {
            int limite = Math.min(3, parkingsAComparer.size());
            for (int i = 0; i < limite; i++) {
                cartesContainer.getChildren().add(creerCarteParking(parkingsAComparer.get(i)));
            }
        }

        root.setCenter(cartesContainer);

        Button btnRetour = new Button("← Retour à la recherche");
        btnRetour.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;");
        if (onRetour != null) {
            btnRetour.setOnAction(e -> onRetour.run());
        }

        HBox footer = new HBox(btnRetour);
        footer.setPadding(new Insets(16, 0, 0, 0));
        root.setBottom(footer);

        return root;
    }

    private VBox creerCarteParking(Parking p) {
        Tarif tarif = tarifsParParking.get(p.getId());
        int libres = rechercheService.compterPlacesDisponibles(p);
        boolean reservable = rechercheService.possedePlaceReservable(p, null, null);
        double distance = classementService.getDistanceEstimeeKm(p);
        double score = classementService.calculerScoreRecommandation(p, tarif, null, null, 10.0, 10.0, 20);

        Label lblNom = new Label(p.getNom());
        lblNom.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label lblType = new Label("Type : " + p.getType());
        Label lblAdresse = new Label("Adresse : " + p.getAdresse() + " (" + p.getVille() + ")");
        Label lblHoraires = new Label("Horaires : " + p.getHoraires());
        Label lblTarif = new Label("Tarif : " + (tarif != null ? tarif.toString() : "Non renseigné"));
        lblTarif.setStyle("-fx-font-weight: bold;");

        Label lblDistance = new Label("Distance estimée : " + distance + " km");
        Label lblPlaces = new Label("Places libres : " + libres + " / " + p.getPlaces().size());
        Label lblReservable = new Label("Réservation possible : " + (reservable ? "Oui" : "Non"));
        Label lblScore = new Label("Score recommandation : " + score + " / 100");
        lblScore.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2d6a4f;");

        VBox carte = new VBox(8, lblNom, lblType, lblAdresse, lblHoraires, lblTarif,
                lblDistance, lblPlaces, lblReservable, lblScore);
        carte.setPadding(new Insets(16));
        carte.setPrefWidth(270);
        carte.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #95d5b2; -fx-border-width: 1.5; -fx-border-radius: 10;");
        return carte;
    }
}
