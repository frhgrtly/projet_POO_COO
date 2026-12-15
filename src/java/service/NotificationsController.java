package service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import model.Notification;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationsController {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ListView<Notification> listeNotifications;
    @FXML private Label labelCompteur;

    private final ObservableList<Notification> donnees = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Comment chaque ligne de la liste est affichée
        listeNotifications.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Notification n, boolean vide) {
                super.updateItem(n, vide);
                if (vide || n == null) {
                    setText(null);
                    setStyle("");
                } else {
                    String point = n.isStatutLecture() ? "    " : "●  ";
                    String date = n.getDateCreation() == null ? "" : "   —   " + n.getDateCreation().format(FORMAT);
                    setText(point + n.getMessage() + date);
                    setStyle(n.isStatutLecture() ? "" : "-fx-font-weight: bold;");
                }
            }
        });
        listeNotifications.setItems(donnees);
        mettreAJourCompteur();
    }

    /** À appeler après le chargement de l'écran : les notifications de l'utilisateur connecté. */
    public void setNotifications(List<Notification> notifications) {
        donnees.setAll(notifications);
        mettreAJourCompteur();
    }

    @FXML
    private void onMarquerLue() {
        Notification n = listeNotifications.getSelectionModel().getSelectedItem();
        if (n != null) {
            n.marquerCommeLue();
            listeNotifications.refresh();
            mettreAJourCompteur();
        }
    }

    @FXML
    private void onToutMarquerLu() {
        donnees.forEach(Notification::marquerCommeLue);
        listeNotifications.refresh();
        mettreAJourCompteur();
    }

    private void mettreAJourCompteur() {
        long nonLues = donnees.stream().filter(n -> !n.isStatutLecture()).count();
        labelCompteur.setText(nonLues + " non lue(s)");
    }
}
