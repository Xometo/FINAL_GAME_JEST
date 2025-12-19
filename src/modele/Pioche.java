package modele;
import modele.Carte;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.Serializable;

/**
 * Représente la pioche (paquet de cartes) du jeu Jest.

 * La pioche est initialisée avec l'ensemble des cartes du jeu:
 * - 4 cartes Pique (As à Quatre)
 * - 4 cartes Trèfle (As à Quatre)
 * - 4 cartes Carreau (As à Quatre)
 * - 4 cartes Cœur (As à Quatre)
 * - 1 Joker
 * Chaque carte est associée à une condition de trophée conforme aux règles du jeu.

 * Elle est sérialisable
 * afin de permettre la sauvegarde d'une partie en cours.
 */
public class Pioche implements Serializable{
    /** Liste interne des cartes encore présentes dans la pioche. */
    private List<Carte> cartes = new ArrayList<>();

    /**
     * Construit une pioche contenant toutes les cartes du jeu Jest, y compris le Joker,
     * et assigne à chacune sa condition de trophée.
     */
    public Pioche() {
        // PIQUES
        cartes.add(new Carte(Couleur.PIQUE, Valeur.AS, ConditionTrophee.HIGHEST_CLUB));
        cartes.add(new Carte(Couleur.PIQUE, Valeur.DEUX, ConditionTrophee.MAJORITY_THREE));
        cartes.add(new Carte(Couleur.PIQUE, Valeur.TROIS, ConditionTrophee.MAJORITY_TWO));
        cartes.add(new Carte(Couleur.PIQUE, Valeur.QUATRE, ConditionTrophee.LOWEST_CLUB));
        // TREFLES
        cartes.add(new Carte(Couleur.TREFLE, Valeur.AS, ConditionTrophee.HIGHEST_SPADE));
        cartes.add(new Carte(Couleur.TREFLE, Valeur.DEUX, ConditionTrophee.LOWEST_HEART));
        cartes.add(new Carte(Couleur.TREFLE, Valeur.TROIS, ConditionTrophee.HIGHEST_HEART));
        cartes.add(new Carte(Couleur.TREFLE, Valeur.QUATRE, ConditionTrophee.LOWEST_SPADE));
        // CARREAUX
        cartes.add(new Carte(Couleur.CARREAU, Valeur.AS, ConditionTrophee.MAJORITY_FOUR));
        cartes.add(new Carte(Couleur.CARREAU, Valeur.DEUX, ConditionTrophee.HIGHEST_DIAMOND));
        cartes.add(new Carte(Couleur.CARREAU, Valeur.TROIS, ConditionTrophee.LOWEST_DIAMOND));
        cartes.add(new Carte(Couleur.CARREAU, Valeur.QUATRE, ConditionTrophee.BEST_JEST_NO_JOKER));
        // COEURS
        cartes.add(new Carte(Couleur.COEUR, Valeur.AS, ConditionTrophee.JOKER_HOLDER));
        cartes.add(new Carte(Couleur.COEUR, Valeur.DEUX, ConditionTrophee.JOKER_HOLDER));
        cartes.add(new Carte(Couleur.COEUR, Valeur.TROIS, ConditionTrophee.JOKER_HOLDER));
        cartes.add(new Carte(Couleur.COEUR, Valeur.QUATRE, ConditionTrophee.JOKER_HOLDER));
        // JOKER
        cartes.add(new Carte(Couleur.JOKER, Valeur.JOKER, ConditionTrophee.BEST_JEST));
    }

    /**
     * Mélange aléatoirement l'ordre des cartes restantes dans la pioche.
     * Effet de bord: modifie l'ordre interne de la liste des cartes.
     */
    public void melanger() {
        Collections.shuffle(cartes);
    }

    /**
     * Ajoute une liste de cartes au bas de la pioche (en fin de liste).
     *
     * @param c les cartes à réinsérer dans la pioche (peut être vide, non nul recommandé)
     */
    public void ajouterCartes(List<Carte> c) {
        cartes.addAll(c);
    }

    /**
     * Retire depuis le haut de la pioche jusqu'à nb cartes et les retourne.
     * Si la pioche contient moins de nb cartes, retourne toutes les cartes restantes.
     *
     * @param nb le nombre maximal de cartes à distribuer (>= 0)
     * @return une nouvelle liste contenant les cartes distribuées, dans l'ordre de retrait
     */
    public List<Carte> distribuer(int nb) {
        List<Carte> main = new ArrayList<>();

        for (int i = 0; i < nb && !cartes.isEmpty(); i++) {
            main.add(cartes.remove(0));
        }

        return main;
    }

    /**
     * Indique si la pioche ne contient plus aucune carte.
     *
     * @return true si la pioche est vide, false sinon
     */
    public boolean estVide() {
        return cartes.isEmpty();
    }

    /**
     * Donne le nombre de cartes restantes dans la pioche.
     *
     * @return la taille actuelle de la pioche
     */
    public int size() {
        return cartes.size();
    }

}