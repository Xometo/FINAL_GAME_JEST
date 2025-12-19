package fonctionnalite_supplementaire;

import java.util.List;

import modele.*;

/**
 * Extension qui ajoute deux cartes Joker supplémentaires à la pioche au démarrage.
 *
 * Cette extension modifie uniquement le contenu de la pioche en y insérant deux
 * jokers puis mélange la pioche. E
 */
public class ExtensionJoker implements Extension {

    /**
     * Nom de l'extension.
     *
     * @return "Extension Double Joker"
     */
    @Override
    public String getNom() { return "Extension Double Joker"; }

    /**
     * Ajoute deux Jokers à la pioche puis mélange celle‑ci.
     *
     * @param pioche la pioche de la partie à enrichir (non nulle)
     */
    @Override
    public void modifierPioche(Pioche pioche) {
        // Ajoute 2 Jokers supplémentaires dans la pioche
        pioche.ajouterCartes(List.of(
                new Carte(Couleur.JOKER, Valeur.JOKER, ConditionTrophee.BEST_JEST),
                new Carte(Couleur.JOKER, Valeur.JOKER, ConditionTrophee.BEST_JEST)
        ));
        pioche.melanger();
        System.out.println("> Extension activée : 2 Jokers ajoutés !");
    }
}