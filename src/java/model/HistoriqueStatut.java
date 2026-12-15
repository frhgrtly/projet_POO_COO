package model;
import java.time.LocalDateTime;

public class HistoriqueStatut {
    private Long id;
    private String ancienStatut;
    private String nouveauStatut;
    private LocalDateTime dateChangement;
    private String source;

    public HistoriqueStatut(Long id, String ancienStatut, String nouveauStatut, String source) {
        this.id = id;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.source = source;
    }


    public void enregistrerChangement() {
        this.dateChangement = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getAncienStatut() { return ancienStatut; }
    public String getNouveauStatut() { return nouveauStatut; }
    public LocalDateTime getDateChangement() { return dateChangement; }
    public String getSource() { return source; }

    @Override
    public String toString() {
        return "Historique{" + ancienStatut + " -> " + nouveauStatut
                + ", source=" + source + ", date=" + dateChangement + "}";
    }

}
