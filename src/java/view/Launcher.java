package view;

/**
 * Classe de démarrage : elle n'étend pas Application, ce qui évite l'erreur
 * "composants d'exécution JavaFX manquants" quand on lance depuis IntelliJ.
 * Lancer CETTE classe (Run 'Launcher.main()') au lieu de MainApp.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
