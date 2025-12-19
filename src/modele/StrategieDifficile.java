package modele;


import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

/**
 * Stratégie « difficile » pour l’IA de Jest.

 * Cette stratégie essaye de prendre des décisions plus pertinentes que la stratégie
 * aléatoire:
 * - Lors de la création de l’offre, elle place en carte visible celle jugée la plus forte
 *   (comparaison par valeur faciale puis par force de couleur)
 * - Lors du choix d’une carte à prendre, elle simule le score potentiel de son Jest si
 *   elle récupère la carte visible d’une offre adverse et choisit celle maximisant ce score.

 * Remarque: si aucune offre valide n’est disponible, elle bascule sur la stratégie facile.
 */
class StrategieDifficile implements Strategie , Serializable {

    /**
     * Construit l'offre du joueur en ordonnant ses deux cartes pour rendre visible la plus forte.
     *
     * @param joueur le joueur pour lequel l'offre est générée (non nul)
     * @return une offre avec carteVisible = meilleure carte et carteCachee = l'autre carte
     * @throws IndexOutOfBoundsException si la main du joueur contient moins de deux cartes
     */
    @Override
    public Offre faireOffre(Joueur joueur) {
        List<Carte> main = joueur.getMain();
        Carte c1 = main.get(0);
        Carte c2 = main.get(1);

        // Choisit l'ordre des cartes pour montrer la plus forte en visible
        if (comparerCartes(c1, c2) > 0) {
            return new Offre(c1, c2, joueur);
        } else {
            return new Offre(c2, c1, joueur);
        }
    }

    /**
     * Choisit la meilleure carte à prendre parmi les offres disponibles en simulant le score.

     * Pour chaque offre complète adverse, la stratégie simule l'ajout de la carte visible au Jest
     * du joueur et évalue le score via CalculateurScore. Elle retient l'offre qui maximise ce score
     * et récupère la carte correspondante. Si aucune offre valide n'existe, elle délègue à la
     * stratégie facile.

     * @param joueur le joueur qui effectue la prise
     * @param offresDisponibles les offres de ce tour (certaines peuvent être incomplètes ou appartenir au joueur)
     * @return la carte choisie et retirée de l'offre cible, ou null si aucun choix possible
     */
    @Override
    public Carte choisirCarte(Joueur joueur, List<Offre> offresDisponibles) {
        CalculateurScore calc = new CalculateurScore(); // simulateur de score pour choisir la meilleure carte
        int maxScore = Integer.MIN_VALUE;
        boolean prendreVisible = true;
        Offre offreCible = null;

        // Parcourt toutes les offres valides
        for (Offre o : offresDisponibles) {
            if (!o.estComplete() || o.getProprietaire() == joueur) continue;

            // Simule le score si le joueur prend la carte visible
            List<Carte> simJest = new ArrayList<>(joueur.getJest());
            simJest.add(o.getCarteVisible());
            int score = calc.calculerScoreCartes(simJest);

            // Garde la carte qui maximise le score
            if (score > maxScore) {
                maxScore = score;
                prendreVisible = true;
                offreCible = o;
            }
        }

        // Si aucune offre valide n'est trouvée, utilise la stratégie facile
        if (offreCible == null) {
            return new StrategieFacile().choisirCarte(joueur, offresDisponibles);
        }

        // Retire la carte choisie (ici la carte visible)
        return offreCible.retirerCarte(prendreVisible);
    }

    /**
     * Compare deux cartes pour l'ordonnancement interne de la stratégie.
     *
     * @param c1 première carte à comparer
     * @param c2 seconde carte à comparer
     * @return positif si c1 > c2, négatif si c1 < c2, 0 si égalité
     */
    private int comparerCartes(Carte c1, Carte c2) {
        int v1;
        if (c1.getCouleur() == Couleur.JOKER) {
            v1 = 0;
        } else {
            v1 = c1.getValeurFaciale();
        }

        int v2;
        if (c2.getCouleur() == Couleur.JOKER) {
            v2 = 0;
        } else {
            v2 = c2.getValeurFaciale();
        }

        if (v1 != v2) return v1 - v2; // comparaison par valeur faciale
        return c1.getCouleur().force - c2.getCouleur().force; // comparaison par force de couleur si égal
    }
}
