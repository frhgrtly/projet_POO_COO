package service;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Gestionnaire;
import model.Signalement;

import java.util.List;

public class TraitementSignalementController {

    @FXML private TableView<Signalement> tableSignalements;
    @FXML private TableColumn<Signalement, String> colId;
    @FXML private TableColumn<Signalement, String> colType;
    @FXML private TableColumn<Signalement, String> colDescription;
    @FXML private TableColumn<Signalement, String> colDate;
    @FXML private TableColumn<Signalement, String> colStatut;
    @FXML private TextField champCommentaire;
    @FXML private Label labelMessage;

    private final ObservableList<Signalement> donnees = FXCollections.observableArrayList();
    private Gestionnaire gestionnaire;

    /** Appelée automatiquement quand l'écran est chargé. */
    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getId()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        colDescription.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateCreation().toString()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatutValidation().name()));
        tableSignalements.setItems(donnees);
    }

    /** À appeler après le chargement de l'écran : donne la liste à afficher. */
    public void setSignalements(List<Signalement> signalements) {
        donnees.setAll(signalements);
    }

    /** À appeler après le chargement de l'écran : le gestionnaire connecté. */
    public void setGestionnaire(Gestionnaire gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    @FXML
    private void onAccepter() {
        traiter(true);
    }

    @FXML
    private void onRejeter() {
        traiter(false);
    }

    private void traiter(boolean accepte) {
        if (gestionnaire == null) {
            afficher("Aucun gestionnaire connecté.", true);
            return;
        }
        Signalement s = tableSignalements.getSelectionModel().getSelectedItem();
        if (s == null) {
            afficher("Sélectionne d'abord un signalement dans le tableau.", true);
            return;
        }
        String commentaire = champCommentaire.getText();
        if (commentaire == null || commentaire.isBlank()) {
            afficher("Écris un commentaire avant de décider.", true);
            return;
        }

        try {
            // Ta méthode : décision + changement d'état de la place + historique + notification
            gestionnaire.traiterSignalement(s, accepte, commentaire);

            tableSignalements.refresh();
            champCommentaire.clear();
            afficher("Signalement #" + s.getId() + (accepte ? " accepté." : " rejeté."), false);
        } catch (IllegalStateException e) {
            afficher(e.getMessage(), true);   // ex. : "Signalement déjà traité"
        }
    }

    private void afficher(String texte, boolean erreur) {
        labelMessage.getStyleClass().remove("message-erreur");
        if (erreur) {
            labelMessage.getStyleClass().add("message-erreur");
        }
        labelMessage.setText(texte);
    }
}
