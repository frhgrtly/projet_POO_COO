package model;
import java.time.LocalDateTime;

public class Notification {
    private long id;
    private String message;
    private LocalDateTime DateCreation;
    private Boolean StatutLecture;



    public Notification(Long id, String message) {
        this.id = id;
        this.message = message;
        this.StatutLecture = false;
    }


    public void envoyer() {
        this.DateCreation = LocalDateTime.now();
        this.StatutLecture = false;
    }


    public void marquerCommeLue() {
        this.StatutLecture = true;
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
    public LocalDateTime getDateCreation() { return DateCreation; }
    public boolean isStatutLecture() { return StatutLecture; }

    @Override
    public String toString() {
        return "Notification{" + message + ", lue=" + StatutLecture + ", date=" + DateCreation + "}";
    }



}
