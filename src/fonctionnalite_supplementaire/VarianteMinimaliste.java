package fonctionnalite_supplementaire;
import modele.*;
import java.util.List;
import java.util.stream.Collectors;
import java.io.Serializable;

/**
 * Variante « minimaliste » du calcul des scores.
 * Cette variante additionne simplement les valeurs faciales des cartes du jest,
 * sans appliquer les règles détaillées du calculateur standard (couleurs, Joker,
 * bonus de paires, etc.).

 * La classe implémente l'interface VisitorScore et est sérialisable pour permettre
 * la sauvegarde/chargement d'une partie utilisant cette variante.
 */
public class VarianteMinimaliste implements VisitorScore, Serializable {

    /**
     * Visite un joueur et retourne la somme des valeurs de son jest.
     * @param joueur joueur évalué
     * @return somme des valeurs faciales de ses cartes
     */
    @Override
    public int visit(Joueur joueur) {
        return calculerScoreCartes(joueur.getJest());
    }

    /**
     * Additionne les valeurs faciales des cartes fournies.
     * @param jest liste de cartes (peut être vide)
     * @return somme des valeurs faciales (Joker compte pour 0)
     */
    @Override
    public int calculerScoreCartes(List<Carte> jest) {
        int score = 0;
        for (Carte c : jest) {
            score += c.getValeurFaciale();
        }
        return score;
    }

    /**
     * Affiche le détail minimaliste du calcul pour un joueur.
     * Présente la liste compacte des cartes, puis la somme des valeurs.
     * @param j joueur concerné
     */
    @Override
    public void afficherDetails(Joueur j) {
        List<Carte> jest = j.getJest();
        System.out.println(j.getNom() + " (Minimaliste) : " + jest.stream().map(Carte::toStringCourt).collect(Collectors.joining("  ")));
        int total = calculerScoreCartes(jest);
        System.out.println("  Calcul simple (somme des valeurs) = " + total + "\n");
    }
}