package modele;


import java.util.List;
import java.io.Serializable;

/**
 * Interface visiteur pour le calcul et l'affichage des scores dans le jeu Jest.

 * Elle définit les opérations minimales utilisées par la partie pour :
 * - évaluer le score d'un joueur,
 * - calculer un score à partir d'une liste de cartes,
 * - afficher le détail du calcul pour aider à la compréhension des règles.

 * Cette interface est sérialisable afin de permettre la sauvegarde/chargement d'une partie en cours.
 */
public interface VisitorScore extends Serializable {
    /**
     * Évalue un joueur et retourne son score total.
     *
     * @param joueur joueur évalué
     * @return score total du joueur
     */
    int visit(Joueur joueur);

    /**
     * Calcule le score pour une liste de cartes (le « jest » d'un joueur).
     *
     * @param cartes cartes à évaluer (peut être vide)
     * @return score calculé
     */
    int calculerScoreCartes(List<Carte> cartes);

    /**
     * Affiche en console le détail du calcul du score pour un joueur.
     *
     * @param joueur joueur concerné
     */
    void afficherDetails(Joueur joueur);
}