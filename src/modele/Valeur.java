package modele;

/**
 * Énumération des valeurs de cartes utilisées dans le jeu Jest.

 * Chaque constante possède une valeur faciale entière utilisée pour les comparaisons et le
 * calcul des scores. Par convention, le Joker a une valeur faciale de 0.
 */
public enum Valeur {

    JOKER(0),

    AS(1),

    DEUX(2),

    TROIS(3),

    QUATRE(4);

    /** Valeur numérique associée à la carte (utilisée pour l'ordre et certains calculs de score). */
    public final int valeurFaciale;

    /**
     * Construit une valeur de carte avec sa valeur faciale associée.
     *
     * @param v valeur entière représentant la force faciale de la carte
     */
    Valeur(int v) {
        this.valeurFaciale = v;
    }
}