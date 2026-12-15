package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import service.EcoScore;

public class EcoScoreView {

    private final EcoScore ecoScore;

    public EcoScoreView(EcoScore ecoScore) {
        this.ecoScore = ecoScore;
    }

    public Parent getView(Runnable onRetour) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f4f7f5;");

        Label titre = new Label("PARKGREEN — Mon EcoScore & Contributions");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label mention = new Label(ecoScore.getMentionEstimation());
        mention.setStyle("-fx-font-style: italic; -fx-text-fill: #52796f;");

        VBox header = new VBox(4, titre, mention);
        header.setPadding(new Insets(0, 0, 18, 0));
        root.setTop(header);


        VBox carteScore = creerIndicateur("Score Eco Citoyen", ecoScore.calculerScoreGlobal() + " / 100");
        VBox carteTemps = creerIndicateur("Temps économisé (est.)", ecoScore.getTempsEconomise() + " min");
        VBox carteDistance = creerIndicateur("Distance évitée (est.)", ecoScore.getDistanceEvitee() + " km");
        VBox carteCo2 = creerIndicateur("CO₂ évité (est.)", ecoScore.getCo2Estime() + " kg");

        HBox grilleIndicateurs = new HBox(14, carteScore, carteTemps, carteDistance, carteCo2);
        grilleIndicateurs.setAlignment(Pos.CENTER);


        Label titreHist = new Label("Historique de vos contributions");
        titreHist.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label detailsHist = new Label(ecoScore.afficherHistorique());
        detailsHist.setWrapText(true);

        VBox blocHistorique = new VBox(8, titreHist, detailsHist);
        blocHistorique.setPadding(new Insets(14));
        blocHistorique.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #d8e2dc; -fx-border-radius: 8;");

        VBox centre = new VBox(18, grilleIndicateurs, blocHistorique);
        root.setCenter(centre);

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

    private VBox creerIndicateur(String libelle, String valeur) {
        Label lblVal = new Label(valeur);
        lblVal.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2d6a4f;");

        Label lblTitre = new Label(libelle);
        lblTitre.setStyle("-fx-text-fill: #495057;");

        VBox box = new VBox(6, lblVal, lblTitre);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(16));
        box.setPrefWidth(190);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #b7e4c7; -fx-border-radius: 10;");
        return box;
    }
}
