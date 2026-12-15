package model;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Parking {
    public static final String PUBLIC = "PUBLIC";
    public static final String PRIVE = "PRIVE";

    public static final String EN_ATTENTE_VALIDATION = "EN_ATTENTE_VALIDATION";
    public static final String PUBLIE = "PUBLIE";
    public static final String REFUSE = "REFUSE";
    public static final String FERME = "FERME";

    private static final Pattern HORAIRES = Pattern.compile("(\\d{2}):(\\d{2})-(\\d{2}):(\\d{2})");

    private Long id;
    private String nom;
    private String type;
    private String adresse;
    private String ville;
    private String quartier;
    private String horaires;
    private String statut;

    private Long gestionnaireId;
    private final List<Place> places = new ArrayList<>();

    public Parking(Long id, String nom, String type, String adresse, String ville,
                   String quartier, String horaires, String statut, Long gestionnaireId) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.adresse = adresse;
        this.ville = ville;
        this.quartier = quartier;
        this.horaires = horaires;
        this.statut = statut;
        this.gestionnaireId = gestionnaireId;
    }

    /** Valide les informations saisies pour une fiche de parking. */
    public static void verifierInformations(String nom, String type, String adresse, String ville, String horaires) {
        if (nom == null || nom.isBlank() || adresse == null || adresse.isBlank()
                || ville == null || ville.isBlank()) {
            throw new IllegalArgumentException("Le nom, l'adresse et la ville sont obligatoires.");
        }
        if (!PUBLIC.equals(type) && !PRIVE.equals(type)) {
            throw new IllegalArgumentException("Le type de parking doit être Public ou Privé.");
        }
        if (!horairesValides(horaires)) {
            throw new IllegalArgumentException("Horaires invalides. Format attendu : 06:00-23:00 ou 24h/24.");
        }
    }

    /** Accepte "24h/24" ou "HH:mm-HH:mm" (ex : 06:00-23:00). */
    public static boolean horairesValides(String horaires) {
        if (horaires == null) {
            return false;
        }
        String h = horaires.trim();
        if (h.equalsIgnoreCase("24h/24")) {
            return true;
        }
        Matcher m = HORAIRES.matcher(h);
        if (!m.matches()) {
            return false;
        }
        return Integer.parseInt(m.group(1)) < 24 && Integer.parseInt(m.group(3)) < 24
                && Integer.parseInt(m.group(2)) < 60 && Integer.parseInt(m.group(4)) < 60;
    }

    public void ajouterPlace(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("La place est obligatoire.");
        }
        for (Place existante : places) {
            if (existante.getNumero() == place.getNumero()) {
                throw new IllegalArgumentException("La place n°" + place.getNumero() + " existe déjà dans ce parking.");
            }
        }
        place.setParkingId(this.id);
        places.add(place);
    }

    public void modifierInformations(String nom, String type, String adresse, String ville,
                                     String quartier, String horaires) {
        verifierInformations(nom, type, adresse, ville, horaires);
        this.nom = nom.trim();
        this.type = type;
        this.adresse = adresse.trim();
        this.ville = ville.trim();
        this.quartier = (quartier == null || quartier.isBlank()) ? null : quartier.trim();
        this.horaires = horaires.trim();
    }

    public String afficherInformations() {
        return nom + " (" + (PUBLIC.equals(type) ? "Public" : "Privé") + ")\n"
                + adresse + ", " + (quartier == null ? "" : quartier + ", ") + ville + "\n"
                + "Horaires : " + horaires + "\n"
                + "Statut : " + statut + "\n"
                + "Places : " + places.size();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public String getType() { return type; }
    public String getAdresse() { return adresse; }
    public String getVille() { return ville; }
    public String getQuartier() { return quartier; }
    public String getHoraires() { return horaires; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Long getGestionnaireId() { return gestionnaireId; }
    public List<Place> getPlaces() { return places; }

    @Override
    public String toString() {
        return nom + " (" + ville + ")";
    }
}