package fonctionnalite_supplementaire;
import modele.*;
import java.util.List;
import java.io.Serializable;

/**
 * Variante de calcul des scores où « le plus petit score gagne ».
 *
 * Cette classe réutilise le calcul standard de {@link modele.CalculateurScore}
 * puis inverse simplement le résultat (multiplication par -1). Ainsi, le
 * vainqueur selon cette variante sera celui qui avait le score le plus faible
 * avec les règles classiques. La classe est sérialisable afin de permettre la
 * sauvegarde/chargement d'une partie utilisant cette variante.
 */
public class VarianteInversee extends CalculateurScore implements Serializable {
    /**
     * Calcule le score inversé d'un jest.
     * Le score standard est évalué via {@link CalculateurScore#calculerScoreCartes(List)}
     * puis multiplié par -1, de sorte qu'un score élevé dans cette variante
     * correspond à un score faible dans les règles classiques.

     * @param jest les cartes du jest à évaluer (peut être vide)
     * @return le score inversé (opposé arithmétique du score standard)
     */
    @Override
    public int calculerScoreCartes(List<Carte> jest) {
        // On utilise le calcul normal
        int scoreNormal = super.calculerScoreCartes(jest);
        // On inverse le score (le gagnant sera celui avec le "plus petit" score devenu le plus grand ici)
        // Ou simplement : le jeu affichera un score négatif, et le "max" gagnera (donc le plus proche de 0 ou positif).
        // Pour faire simple ici : on multiplie par -1.
        return scoreNormal * -1;
    }

    /**
     * Affiche une bannière indiquant la variante inversée
     * @param j le joueur pour lequel on affiche le détail de calcul
     */
    @Override
    public void afficherDetails(Joueur j) {
        System.out.println("--- MODE INVERSÉ (Le plus petit score gagne) ---");
        super.afficherDetails(j);
    }
}