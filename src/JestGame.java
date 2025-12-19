import java.util.Scanner;
import modele.*;
import fonctionnalite_supplementaire.SauvegardeManager;

/**
 * Cette classe lance le jeu en mode console. Au démarrage, elle propose:
 * - de créer une nouvelle partie,
 * - ou de charger une partie précédemment sauvegardée via le SauvegardeManager.
 */
public class JestGame {
    /**
     * Méthode principale exécutée au lancement du programme.

     * Affiche un menu simple pour créer une nouvelle partie ou charger une sauvegarde,
     * puis délègue l’exécution à l’instance de modele.Partie.

     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        System.out.println("=== JEST GAME ===");
        System.out.println("1. Nouvelle Partie");
        System.out.println("2. Charger Partie");

        Scanner sc = new Scanner(System.in);
        String choix = sc.nextLine();

        if (choix.equals("2")) {
            Partie partieChargee = SauvegardeManager.charger();
            if (partieChargee != null) {
                // On remplace l'instance singleton par celle chargée
                Partie.setInstance(partieChargee);
                System.out.println("Chargement de la sauvegarde...");
                Partie.getInstance().jouer(); // Reprend le jeu
                return;
            } else {
                System.out.println("Aucune sauvegarde trouvée. Création d'une nouvelle partie.");
            }
        }

        // Nouvelle partie standard
        Partie.getInstance().setup();
        Partie.getInstance().jouer();
    }
}