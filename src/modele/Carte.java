package modele;


import java.io.Serializable;

/**
 * Représente une carte du jeu Jest.

 * Une carte est définie par une couleur, une valeur faciale et une condition de trophée
 Cette classe est sérialisable afin de permettre la sauvegarde/chargement des parties.
 */
 public class Carte implements Serializable {
    /** Couleur de la carte (Pique, Trèfle, Carreau, Cœur ou Joker). */
    private Couleur couleur;
    /** Valeur faciale de la carte (As à Quatre, ou Joker). */
    private Valeur valeur;
    /** Condition de trophée associée à cette carte. */
    private ConditionTrophee conditionTrophee;

    /**
     * Construit une carte avec sa couleur, sa valeur et sa condition de trophée.
     *
     * @param couleur           la couleur de la carte
     * @param valeur            la valeur faciale de la carte
     * @param conditionTrophee  la condition de trophée liée à cette carte
     */
    public Carte(Couleur couleur, Valeur valeur, ConditionTrophee conditionTrophee) {
        this.couleur = couleur;
        this.valeur = valeur;
        this.conditionTrophee = conditionTrophee;
    }

    /**
     * Retourne la valeur faciale numérique de la carte.
     *
     * @return la valeur faciale (0 pour le Joker, 1 à 4 sinon)
     */
    public int getValeurFaciale() {
        return valeur.valeurFaciale;
    }

    /**
     * Donne la couleur de la carte.
     *
     * @return la couleur
     */
    public Couleur getCouleur() {
        return couleur;
    }

    /**
     * Donne la condition de trophée associée à cette carte.
     *
     * @return la condition de trophée
     */
    public ConditionTrophee getConditionTrophee() {
        return conditionTrophee;
    }

    /**
     * Représentation abrégée de la carte pour affichage compact.
     * <p>
     * Exemple: "3♠" pour un Trois de Pique; "Joker" pour le Joker.
     *
     * @return une chaîne courte décrivant la carte
     */
    public String toStringCourt() {

        if (couleur == Couleur.JOKER) {
            return "Joker";
        }

        return valeur.valeurFaciale + couleur.symbole;
    }

    /**
     * Représentation standard de la carte encadrée par des crochets.

     * Exemple: "[3♠]" pour un Trois de Pique; "[JOKER]" pour le Joker.

     * @return une chaîne décrivant la carte
     */
    @Override
    public String toString() {

        if (couleur == Couleur.JOKER) {
            return "[JOKER]";
        }

        return "[" + valeur.valeurFaciale + couleur.symbole + "]";
    }

    /**
     * Représentation incluant la condition de trophée associée utilisée pour
     * afficher les trophés en début de partie.

     * Exemple: "[3♠] (Obj: HIGHEST_CLUB)".

     * @return une chaîne détaillée avec l'objectif de trophée
     */
    public String toStringTrophe() {
        return toString() + " (Obj: " + conditionTrophee + ")";
    }
}