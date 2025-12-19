package modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.io.Serializable;


/**
 * Composant chargé de calculer le score d'un joueur à partir de son « jest ».

 * Cette classe implémente le patron Visitor via l'interface VisitorScore afin de
 * séparer la logique de calcul des scores de la représentation des joueurs.

 * Cette classe est sérialisable pour permettre la sauvegarde de la partie en cours.
 */
public class CalculateurScore implements VisitorScore, Serializable {

    /**
     * Visite un joueur et calcule son score final à partir de son jest.
     *
     * @param joueur joueur évalué
     * @return score total calculé
     */
    @Override
    public int visit(Joueur joueur) {
        return calculerScoreCartes(joueur.getJest());
    }


    /**
     * Calcule le score total d'un ensemble de cartes (le « jest » d'un joueur).

     * Règles implémentées:
     * - Piques et Trèfles: + valeur faciale (un As unique de la couleur vaut +5)
     * - Carreaux: - valeur faciale (un As unique de Carreau vaut -5)
     * - Cœurs: si le Joker est présent, cas particuliers:
     *   * 0 Cœur -> +4 (grâce au Joker)
     *   * 4 Cœurs -> les valeurs des Cœurs sont ajoutées
     *   * 1 à 3 Cœurs -> les valeurs des Cœurs sont retranchées
     * - Bonus: pour chaque valeur faciale présente simultanément en Pique et en Trèfle, +2 points.
     *
     * @param jest liste des cartes à évaluer (peut être vide)
     * @return score calculé selon les règles ci-dessus
     */
    @Override
    public int calculerScoreCartes(List<Carte> jest) {

        int score = 0;
        boolean aJoker = false;
        //Ici on va trier les cartes par couleur pour que ce soit plus simple a compter
        List<Carte> coeurs = new ArrayList<>();
        List<Carte> piques = new ArrayList<>();
        List<Carte> trefles = new ArrayList<>();
        List<Carte> carreaux = new ArrayList<>();

        for (Carte c : jest) {
            if (c.getCouleur() == Couleur.JOKER) aJoker = true;
            else if (c.getCouleur() == Couleur.COEUR) coeurs.add(c);
            else if (c.getCouleur() == Couleur.PIQUE) piques.add(c);
            else if (c.getCouleur() == Couleur.TREFLE) trefles.add(c);
            else if (c.getCouleur() == Couleur.CARREAU) carreaux.add(c);
        }

        //On ajoute les valeurs des cartes simples
        score += valCouleur(piques, true);
        score += valCouleur(trefles, true);
        score -= valCouleur(carreaux, false);

        //On verifie le nombre de coeurs pour savoir si on ajoute ou soustrait
        int valCoeurs = valCouleur(coeurs, true);
        if (aJoker) {
            if (coeurs.isEmpty()) score += 4;
            else if (coeurs.size() == 4) score += valCoeurs;
            else score -= valCoeurs;
        }

        // Applications du bonus "Si vous avez un Pique et un Trèfle de la même valeur faciale, la paire vaut un bonus de 2 points en plus de la valeur faciale des cartes."
        Set<Integer> vPiques = new HashSet<>();
        for (Carte c : piques) {
            vPiques.add(c.getValeurFaciale());
        }

        Set<Integer> vTrefles = new HashSet<>();
        for (Carte c : trefles) {
            vTrefles.add(c.getValeurFaciale());
        }

        for (Integer v : vPiques) {
            if (vTrefles.contains(v)) {
                score += 2;
            }
        }


        return score;
    }

    /**
     * Somme les valeurs faciales d'une liste de cartes d'une même couleur.
     * Règle spéciale: si la liste contient exactement un As (valeur 1), il compte pour 5.
     * Le paramètre isPositive est ignoré dans l'implémentation actuelle
     *
     * @param cartes cartes d'une même couleur
     * @param isPositive indicateur théorique de polarité (non utilisé)
     * @return la somme des valeurs (avec As unique compté 5)
     */
    private int valCouleur(List<Carte> cartes, boolean isPositive) {
        int t = 0;
        boolean seul = (cartes.size() == 1);
        for (Carte c : cartes) {
            int v = c.getValeurFaciale();
            if (v == 1 && seul) v = 5;
            t += v;
        }
        return t;
    }

    
    /**
     * Affiche dans la console le détail du calcul du score pour un joueur.
     
     * Montre d’abord la liste courte des cartes du jest, puis pour chacune une explication
     * (+x, -x, cas particulier de l’As unique, Joker, etc.) et enfin le bonus Pique/Trèfle.
     * Cette méthode est destinée à la compréhension des règles par l’utilisateur.
     *
     * @param j joueur dont on détaille le calcul (non nul)
     */
    @Override
    public void afficherDetails(Joueur j) {
        List<Carte> jest = j.getJest();
        System.out.println(j.getNom() + " : " + jest.stream().map(Carte::toStringCourt).collect(Collectors.joining("  ")));

        boolean aJoker = false;
        List<Carte> coeurs = new ArrayList<>();
        List<Carte> piques = new ArrayList<>();
        List<Carte> trefles = new ArrayList<>();
        List<Carte> carreaux = new ArrayList<>();

        for (Carte c : jest) {
            if (c.getCouleur() == Couleur.JOKER) aJoker = true;
            else if (c.getCouleur() == Couleur.COEUR) coeurs.add(c);
            else if (c.getCouleur() == Couleur.PIQUE) piques.add(c);
            else if (c.getCouleur() == Couleur.TREFLE) trefles.add(c);
            else if (c.getCouleur() == Couleur.CARREAU) carreaux.add(c);
        }

        StringBuilder details = new StringBuilder("  ");

        for (Carte c : jest) {
            int val = c.getValeurFaciale();
            String explication = "";

            if (c.getCouleur() == Couleur.PIQUE || c.getCouleur() == Couleur.TREFLE) {
                boolean unique = (c.getCouleur() == Couleur.PIQUE && piques.size() == 1) || (c.getCouleur() == Couleur.TREFLE && trefles.size() == 1);
                if (val == 1 && unique) explication = "+5 (As unique)";
                else explication = "+" + val;
            }
            else if (c.getCouleur() == Couleur.CARREAU) {
                boolean unique = (carreaux.size() == 1);
                if (val == 1 && unique) explication = "-5 (As unique)";
                else explication = "-" + val;
            }
            else if (c.getCouleur() == Couleur.COEUR) {
                if (!aJoker) explication = "0";
                else if (coeurs.size() == 4) explication = "+" + val;
                else explication = "-" + val;
            }
            else if (c.getCouleur() == Couleur.JOKER) {
                if (coeurs.isEmpty()) explication = "+4";
                else explication = "0";
            }

            details.append(c.toStringCourt()).append("=").append(explication).append(" | ");
        }

        int bonus = 0;
        Set<Integer> vPiques = piques.stream().map(Carte::getValeurFaciale).collect(Collectors.toSet());
        Set<Integer> vTrefles = trefles.stream().map(Carte::getValeurFaciale).collect(Collectors.toSet());
        for (Integer v : vPiques) if (vTrefles.contains(v)) bonus += 2;

        details.append("Bonus=").append(bonus);
        System.out.println(details.toString());
        System.out.println("  TOTAL = " + calculerScoreCartes(jest) + "\n");
    }
}