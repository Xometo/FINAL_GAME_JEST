package fonctionnalite_supplementaire;

import java.io.Serializable;
import modele.Pioche;

/**
 * Interface pour extension de cartes pour Jest.
 * Une extension peut modifier la composition ou l'état de la pioche au démarrage
 * (par exemple en ajoutant des cartes spéciales) et expose un nom lisible utilisé
 * dans les menus/affichages. L'interface est sérialisable afin de permettre la
 * sauvegarde et le chargement d'une partie incluant ses extensions.
 */
public interface Extension extends Serializable {
    /**
     * Applique les modifications propres à l'extension sur la pioche.
     *
     * @param pioche la pioche de la partie à ajuster (non nulle)
     */
    void modifierPioche(Pioche pioche);

    /**
     * Nom de l'extension.
     *
     * @return le nom de l'extension
     */
    String getNom();
}