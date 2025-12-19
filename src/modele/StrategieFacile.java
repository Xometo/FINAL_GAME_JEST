package modele;
import modele.Carte;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;

/**
 * Implémentation « facile » (aléatoire) de la stratégie d’IA pour le jeu Jest.
 * <p>
 * Cette stratégie ne prend aucune décision « intelligente » :
 * - Lors de la création de l’offre, elle mélange la main du joueur et choisit simplement
 *   les deux premières cartes pour constituer l’offre (une visible, une cachée).
 * - Lors du choix d’une carte à prendre, elle sélectionne la première offre valide qui
 *   n’appartient pas au joueur et prend aléatoirement la carte visible ou cachée.
 * <p>

 */
class StrategieFacile implements Strategie , Serializable {
    /**
     * Crée l’offre du joueur en mélangeant sa main et en prenant les deux premières cartes.
     * <p>

     *
     * @param joueur le joueur pour lequel l’offre est construite (non nul)
     * @return une nouvelle offre composée d’une carte visible et d’une carte cachée
     * @throws IndexOutOfBoundsException si la main contient moins de 2 cartes
     */
    @Override
    public Offre faireOffre(Joueur joueur) {
        List<Carte> main = joueur.getMain();
        Collections.shuffle(main);
        return new Offre(main.get(0), main.get(1), joueur);
    }

    /**
     * Choisit une carte à récupérer parmi les offres disponibles.

     * La stratégie filtre d’abord les offres complètes ne provenant pas du joueur, puis
     * sélectionne la première d’entre elles et prend aléatoirement soit la carte visible,
     * soit la carte cachée.
     *
     * @param joueur le joueur qui effectue le choix (non nul)
     * @param offresDisponibles la liste des offres présentées ce tour (peut contenir des offres incomplètes)
     * @return la carte choisie, ou null s’il n’existe aucune offre valide
     */
    @Override
    public Carte choisirCarte(Joueur joueur, List<Offre> offresDisponibles) {
        // Filtre les offres complètes qui ne viennent pas du joueur
        List<Offre> valides = new ArrayList<>();
        for (Offre o : offresDisponibles) {
            if (o.estComplete() && o.getProprietaire() != joueur) {
                valides.add(o);
            }
        }
        if (valides.isEmpty()) return null;
        // Prend aléatoirement soit la carte visible soit la carte cachée de la première offre
        return valides.get(0).retirerCarte(Math.random() < 0.5);
    }
}