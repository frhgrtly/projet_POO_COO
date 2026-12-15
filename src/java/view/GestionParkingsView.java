package view;

import model.Gestionnaire;
import model.Parking;
import model.Place;
import model.Tarif;
import service.AuthService;
import service.ParkingService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.function.Function;

/** Espace du gestionnaire : parkings, places (état physique), tarifs et horaires. */
public class GestionParkingsView {
    private final Gestionnaire gestionnaire;
    private final ParkingService parkingService = new ParkingService();
    private final AuthService authService = AuthService.getInstance();

    private final ObservableList<Parking> parkings = FXCollections.observableArrayList();
    private final ObservableList<Place> places = FXCollections.observableArrayList();
    private final ObservableList<Tarif> tarifs = FXCollections.observableArrayList();

    private final ComboBox<Parking> cbParking = new ComboBox<>();
    private final Label lblFeedback = new Label();
    private final TextField txtHoraires = new TextField();

    public GestionParkingsView(Gestionnaire gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-background");
        root.setTop(creerBarreNavigation());

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getStyleClass().add("eco-tab-pane");
        tabPane.getTabs().addAll(
                new Tab("Mes parkings", creerOngletParkings()),
                new Tab("Places (état physique)", creerOngletPlaces()),
                new Tab("Tarifs et horaires", creerOngletTarifs()));

        cbParking.setItems(parkings);
        cbParking.setPrefWidth(320);
        cbParking.setPromptText("Choisir un parking");
        cbParking.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, nouveau) -> chargerPlacesEtTarifs());

        Label lblSelection = new Label("Parking sélectionné (onglets Places et Tarifs) :");
        lblSelection.getStyleClass().add("section-title");
        HBox selecteur = new HBox(12, lblSelection, cbParking);
        selecteur.setAlignment(Pos.CENTER_LEFT);

        VBox centre = new VBox(12, selecteur, tabPane);
        centre.setPadding(new Insets(20, 25, 5, 25));
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        root.setCenter(centre);

        lblFeedback.setWrapText(true);
        VBox bas = new VBox(lblFeedback);
        bas.setPadding(new Insets(5, 25, 15, 25));
        root.setBottom(bas);

        chargerParkings();
        return root;
    }

    /** Même écran, sans sa barre du haut : pour l'afficher dans les onglets de DashboardGestionnaireView. */
    public Parent getContenu() {
        BorderPane root = (BorderPane) getView();
        root.setTop(null);
        return root;
    }

    // ------------------------------------------------------------------ Navigation

    private HBox creerBarreNavigation() {
        HBox bar = new HBox(15);
        bar.getStyleClass().add("top-navbar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("PARKGREEN — Gestion des parkings");
        brand.getStyleClass().add("navbar-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnProfil = new Button("Mon Profil (" + gestionnaire.getNom() + ")");
        btnProfil.getStyleClass().add("btn-nav");
        btnProfil.setOnAction(e -> MainApp.changerVue(new ProfilView(gestionnaire).getView()));

        Button btnLogout = new Button("Déconnexion");
        btnLogout.getStyleClass().add("btn-brown");
        btnLogout.setOnAction(e -> {
            authService.deconnecter();
            MainApp.changerVue(new ConnexionView().getView());
        });

        bar.getChildren().addAll(brand, spacer, btnProfil, btnLogout);
        return bar;
    }

    // ------------------------------------------------------------------ Onglet 1 : parkings

    private VBox creerOngletParkings() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));

        Label titre = new Label("Mes parkings");
        titre.getStyleClass().add("card-title");

        TableView<Parking> table = new TableView<>(parkings);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(190);
        table.getColumns().add(colonne("Nom", Parking::getNom));
        table.getColumns().add(colonne("Type", p -> Parking.PUBLIC.equals(p.getType()) ? "Public" : "Privé"));
        table.getColumns().add(colonne("Ville / Quartier",
                p -> p.getVille() + (p.getQuartier() == null ? "" : " - " + p.getQuartier())));
        table.getColumns().add(colonne("Horaires", Parking::getHoraires));
        table.getColumns().add(colonne("Statut", Parking::getStatut));

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom du parking");
        ComboBox<String> cbType = new ComboBox<>(FXCollections.observableArrayList("Public", "Privé"));
        cbType.setPromptText("Type");
        TextField txtAdresse = new TextField();
        txtAdresse.setPromptText("Adresse");
        TextField txtVille = new TextField();
        txtVille.setPromptText("Ville");
        TextField txtQuartier = new TextField();
        txtQuartier.setPromptText("Quartier (optionnel)");
        TextField txtHorairesFiche = new TextField();
        txtHorairesFiche.setPromptText("Horaires : 06:00-23:00 ou 24h/24");

        HBox ligne1 = new HBox(10, txtNom, cbType, txtAdresse);
        HBox ligne2 = new HBox(10, txtVille, txtQuartier, txtHorairesFiche);
        for (TextField t : new TextField[]{txtNom, txtAdresse, txtVille, txtQuartier, txtHorairesFiche}) {
            HBox.setHgrow(t, Priority.ALWAYS);
        }

        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, p) -> {
            if (p != null) {
                txtNom.setText(p.getNom());
                cbType.setValue(Parking.PUBLIC.equals(p.getType()) ? "Public" : "Privé");
                txtAdresse.setText(p.getAdresse());
                txtVille.setText(p.getVille());
                txtQuartier.setText(p.getQuartier() == null ? "" : p.getQuartier());
                txtHorairesFiche.setText(p.getHoraires() == null ? "" : p.getHoraires());
            }
        });

        Button btnCreer = new Button("Soumettre un nouveau parking");
        btnCreer.getStyleClass().add("btn-primary");
        btnCreer.setOnAction(e -> {
            try {
                Parking cree = parkingService.creerParking(gestionnaire.getId(), txtNom.getText(),
                        typeVersCode(cbType.getValue()), txtAdresse.getText(), txtVille.getText(),
                        txtQuartier.getText(), txtHorairesFiche.getText());
                chargerParkings();
                succes("Fiche « " + cree.getNom() + " » soumise : elle sera publiée après validation de l'administrateur.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });

        Button btnModifier = new Button("Enregistrer les modifications");
        btnModifier.getStyleClass().add("btn-primary");
        btnModifier.setOnAction(e -> {
            Parking p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                erreur("Sélectionnez d'abord un parking dans le tableau.");
                return;
            }
            try {
                p.modifierInformations(txtNom.getText(), typeVersCode(cbType.getValue()), txtAdresse.getText(),
                        txtVille.getText(), txtQuartier.getText(), txtHorairesFiche.getText());
                parkingService.modifierParking(gestionnaire.getId(), p);
                chargerParkings();
                succes("Parking mis à jour.");
            } catch (Exception ex) {
                erreur(ex);
                chargerParkings();
            }
        });

        Button btnFermeture = new Button("Fermer / Rouvrir le parking");
        btnFermeture.getStyleClass().add("btn-brown");
        btnFermeture.setOnAction(e -> {
            Parking p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                erreur("Sélectionnez d'abord un parking dans le tableau.");
                return;
            }
            try {
                boolean fermer = !Parking.FERME.equals(p.getStatut());
                parkingService.definirFermeture(gestionnaire.getId(), p.getId(), fermer);
                chargerParkings();
                succes(fermer ? "Parking fermé temporairement." : "Parking rouvert.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });

        Button btnVider = new Button("Vider le formulaire");
        btnVider.getStyleClass().add("btn-nav");
        btnVider.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            txtNom.clear();
            cbType.setValue(null);
            txtAdresse.clear();
            txtVille.clear();
            txtQuartier.clear();
            txtHorairesFiche.clear();
        });

        HBox actions = new HBox(10, btnCreer, btnModifier, btnFermeture, btnVider);
        Label aide = new Label("Une nouvelle fiche doit être validée par l'administrateur avant publication (RG05).");
        aide.getStyleClass().add("hint-label");

        box.getChildren().addAll(titre, table, ligne1, ligne2, actions, aide);
        return box;
    }

    // ------------------------------------------------------------------ Onglet 2 : places

    private VBox creerOngletPlaces() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));

        Label titre = new Label("Places et état physique");
        titre.getStyleClass().add("card-title");

        TableView<Place> table = new TableView<>(places);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(230);
        table.getColumns().add(colonne("N° de place", p -> String.valueOf(p.getNumero())));
        table.getColumns().add(colonne("État physique", Place::getStatutPhysique));
        table.getColumns().add(colonne("Réservable", p -> p.isEstReservable() ? "Oui" : "Non"));

        TextField txtNumero = new TextField();
        txtNumero.setPromptText("N° de la place");
        CheckBox chkReservable = new CheckBox("Réservable");
        Button btnAjouter = new Button("Ajouter la place");
        btnAjouter.getStyleClass().add("btn-primary");
        btnAjouter.setOnAction(e -> {
            Parking p = parkingSelectionne();
            if (p == null) {
                erreur("Choisissez d'abord un parking.");
                return;
            }
            try {
                int numero = Integer.parseInt(txtNumero.getText().trim());
                parkingService.ajouterPlace(gestionnaire.getId(), p.getId(), numero, chkReservable.isSelected());
                txtNumero.clear();
                chargerPlacesEtTarifs();
                succes("Place n°" + numero + " ajoutée (état initial : LIBRE).");
            } catch (NumberFormatException ex) {
                erreur("Le numéro de place doit être un nombre entier.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });
        HBox ajout = new HBox(10, txtNumero, chkReservable, btnAjouter);
        ajout.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cbEtat = new ComboBox<>(FXCollections.observableArrayList(Place.ETATS));
        cbEtat.setPromptText("Nouvel état");
        Button btnEtat = new Button("Mettre à jour l'état de la place sélectionnée");
        btnEtat.getStyleClass().add("btn-primary");
        btnEtat.setOnAction(e -> {
            Place pl = table.getSelectionModel().getSelectedItem();
            if (pl == null || cbEtat.getValue() == null) {
                erreur("Sélectionnez une place et un nouvel état.");
                return;
            }
            try {
                parkingService.mettreAJourEtatPlace(gestionnaire.getId(), pl.getId(), cbEtat.getValue());
                chargerPlacesEtTarifs();
                succes("État de la place n°" + pl.getNumero() + " mis à jour et enregistré dans l'historique.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });

        Button btnReservable = new Button("Basculer réservable / non réservable");
        btnReservable.getStyleClass().add("btn-brown");
        btnReservable.setOnAction(e -> {
            Place pl = table.getSelectionModel().getSelectedItem();
            if (pl == null) {
                erreur("Sélectionnez d'abord une place.");
                return;
            }
            try {
                parkingService.modifierReservable(gestionnaire.getId(), pl.getId(), !pl.isEstReservable());
                chargerPlacesEtTarifs();
                succes("Place n°" + pl.getNumero() + " : option « réservable » modifiée.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });
        HBox etat = new HBox(10, cbEtat, btnEtat, btnReservable);
        etat.setAlignment(Pos.CENTER_LEFT);

        Label aide = new Label("Le gestionnaire est la source officielle de l'état physique (RG04) ; chaque changement est historisé.");
        aide.getStyleClass().add("hint-label");

        box.getChildren().addAll(titre, table, ajout, etat, aide);
        return box;
    }

    // ------------------------------------------------------------------ Onglet 3 : tarifs et horaires

    private VBox creerOngletTarifs() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));

        Label titreHoraires = new Label("Horaires du parking");
        titreHoraires.getStyleClass().add("card-title");
        txtHoraires.setPromptText("06:00-23:00 ou 24h/24");
        Button btnHoraires = new Button("Enregistrer les horaires");
        btnHoraires.getStyleClass().add("btn-primary");
        btnHoraires.setOnAction(e -> {
            Parking p = parkingSelectionne();
            if (p == null) {
                erreur("Choisissez d'abord un parking.");
                return;
            }
            try {
                parkingService.modifierHoraires(gestionnaire.getId(), p.getId(), txtHoraires.getText());
                chargerParkings();
                succes("Horaires mis à jour.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });
        HBox ligneHoraires = new HBox(10, txtHoraires, btnHoraires);
        HBox.setHgrow(txtHoraires, Priority.ALWAYS);

        Label titreTarifs = new Label("Tarifs");
        titreTarifs.getStyleClass().add("card-title");
        TableView<Tarif> table = new TableView<>(tarifs);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(170);
        table.getColumns().add(colonne("Type de tarif", Tarif::getTypeTarif));
        table.getColumns().add(colonne("Montant", t -> String.format("%.2f DT", t.getMontant())));
        table.getColumns().add(colonne("Unité", Tarif::getUnite));

        TextField txtType = new TextField();
        txtType.setPromptText("Type (ex : Standard)");
        TextField txtMontant = new TextField();
        txtMontant.setPromptText("Montant (DT)");
        ComboBox<String> cbUnite = new ComboBox<>(FXCollections.observableArrayList(Tarif.UNITES));
        cbUnite.setPromptText("Unité");
        HBox formTarif = new HBox(10, txtType, txtMontant, cbUnite);
        HBox.setHgrow(txtType, Priority.ALWAYS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, t) -> {
            if (t != null) {
                txtType.setText(t.getTypeTarif());
                txtMontant.setText(String.valueOf(t.getMontant()));
                cbUnite.setValue(t.getUnite());
            }
        });

        Button btnAjouter = new Button("Ajouter le tarif");
        btnAjouter.getStyleClass().add("btn-primary");
        btnAjouter.setOnAction(e -> {
            Parking p = parkingSelectionne();
            if (p == null) {
                erreur("Choisissez d'abord un parking.");
                return;
            }
            try {
                parkingService.ajouterTarif(gestionnaire.getId(), p.getId(), txtType.getText(),
                        lireMontant(txtMontant), cbUnite.getValue());
                chargerPlacesEtTarifs();
                succes("Tarif ajouté.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });

        Button btnModifier = new Button("Modifier le tarif sélectionné");
        btnModifier.getStyleClass().add("btn-primary");
        btnModifier.setOnAction(e -> {
            Tarif t = table.getSelectionModel().getSelectedItem();
            if (t == null) {
                erreur("Sélectionnez d'abord un tarif.");
                return;
            }
            try {
                t.modifier(txtType.getText(), lireMontant(txtMontant), cbUnite.getValue());
                parkingService.modifierTarif(gestionnaire.getId(), t);
                chargerPlacesEtTarifs();
                succes("Tarif modifié.");
            } catch (Exception ex) {
                erreur(ex);
                chargerPlacesEtTarifs();
            }
        });

        Button btnSupprimer = new Button("Supprimer le tarif sélectionné");
        btnSupprimer.getStyleClass().add("btn-brown");
        btnSupprimer.setOnAction(e -> {
            Tarif t = table.getSelectionModel().getSelectedItem();
            if (t == null) {
                erreur("Sélectionnez d'abord un tarif.");
                return;
            }
            try {
                parkingService.supprimerTarif(gestionnaire.getId(), t.getId());
                chargerPlacesEtTarifs();
                succes("Tarif supprimé.");
            } catch (Exception ex) {
                erreur(ex);
            }
        });
        HBox actions = new HBox(10, btnAjouter, btnModifier, btnSupprimer);

        box.getChildren().addAll(titreHoraires, ligneHoraires, new Separator(), titreTarifs, table, formTarif, actions);
        return box;
    }

    // ------------------------------------------------------------------ Chargement des données

    private void chargerParkings() {
        Parking precedent = parkingSelectionne();
        try {
            parkings.setAll(parkingService.listerParkings(gestionnaire.getId()));
        } catch (Exception ex) {
            erreur(ex);
            return;
        }
        Parking aSelectionner = null;
        if (precedent != null) {
            for (Parking p : parkings) {
                if (p.getId().equals(precedent.getId())) {
                    aSelectionner = p;
                }
            }
        }
        if (aSelectionner == null && !parkings.isEmpty()) {
            aSelectionner = parkings.get(0);
        }
        cbParking.getSelectionModel().select(aSelectionner);
        chargerPlacesEtTarifs();
    }

    private void chargerPlacesEtTarifs() {
        Parking p = parkingSelectionne();
        if (p == null) {
            places.clear();
            tarifs.clear();
            txtHoraires.clear();
            return;
        }
        txtHoraires.setText(p.getHoraires() == null ? "" : p.getHoraires());
        try {
            places.setAll(parkingService.listerPlaces(gestionnaire.getId(), p.getId()));
            tarifs.setAll(parkingService.listerTarifs(gestionnaire.getId(), p.getId()));
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    // ------------------------------------------------------------------ Outils

    private Parking parkingSelectionne() {
        return cbParking.getSelectionModel().getSelectedItem();
    }

    private static double lireMontant(TextField champ) {
        try {
            return Double.parseDouble(champ.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Montant invalide : entrez un nombre (ex : 1.50).");
        }
    }

    private static String typeVersCode(String libelle) {
        if ("Public".equals(libelle)) {
            return Parking.PUBLIC;
        }
        if ("Privé".equals(libelle)) {
            return Parking.PRIVE;
        }
        return null;
    }

    private static <T> TableColumn<T, String> colonne(String titre, Function<T, String> valeur) {
        TableColumn<T, String> col = new TableColumn<>(titre);
        col.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        return col;
    }

    private void succes(String message) {
        lblFeedback.getStyleClass().setAll("success-label");
        lblFeedback.setText(message);
    }

    private void erreur(String message) {
        lblFeedback.getStyleClass().setAll("error-label");
        lblFeedback.setText(message);
    }

    private void erreur(Exception ex) {
        erreur(ex instanceof SQLException ? "Erreur base de données : " + ex.getMessage() : ex.getMessage());
    }
}