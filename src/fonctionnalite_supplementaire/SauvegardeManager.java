package fonctionnalite_supplementaire;

import modele.Partie;
import java.io.*;

/**
 * Composant de sauvegarde/chargement de parties de Jest.
 *
 * Cette classe fournit deux méthodes statiques pour sérialiser l'instance
 * courante de modele.Partie vers un fichier et la recharger ultérieurement.


 * Remarques d'utilisation:
 * - Le fichier de sauvegarde est créé dans le répertoire de travail courant de l'application.
 * - En cas d'erreur d'entrée/sortie, un message est écrit sur la sortie d'erreur et l'opération échoue
 */
public class SauvegardeManager {

    /** Nom du fichier de sauvegarde*/
    private static final String FILE_NAME = "sauvegarde_jest.ser";

    /**
     * Sérialise l'objet Partie fourni vers le fichier de sauvegarde.
     * @param partie l'instance de Partie (ne doit pas être null et ses champs doivent être sérialisables)
     */
    public static void sauvegarder(Partie partie) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(partie);
            System.out.println("Partie sauvegardée avec succès !");
        } catch (IOException e) {
            System.err.println(" Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Désérialise et retourne l'instance de Partie précédemment sauvegardée.
     *
     * Comportement particulier:
     * - Si le fichier n'existe pas, retourne null sans erreur.
     * - En cas d'erreur d'E/S ou de classe introuvable, écrit un message d'erreur et retourne null.
     *
     * @return l'objet Partie rechargé depuis le disque, ou null si indisponible/erreur
     */
    public static Partie charger() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (Partie) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur lors du chargement : " + e.getMessage());
            return null;
        }
    }
}