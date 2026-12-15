package service;


import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class SignalementController {
    @FXML private ComboBox<String> comboType;
    @FXML private TextArea champDescription;
    @FXML private Label labelMessage;

    @FXML
    public void initialize() {
        comboType.getItems().addAll("PLACE_ENDOMMAGEE", "PLACE_OCCUPEE", "AUTRE");
    }

    @FXML
    private void onEnvoyer() {
        String type = comboType.getValue();
        String description = champDescription.getText();

        if (type == null || description == null || description.isBlank()) {
            labelMessage.setText("Remplis tous les champs.");
            return;
        }
        // Plus tard : new Signalement(...) avec ces valeurs
        labelMessage.setText("Signalement envoyé !");
    }


}
