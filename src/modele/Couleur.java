package modele;

/**
 * Énumération des couleurs utilisées dans Jest.

 * Chaque couleur dispose d'une « force » servant à départager les cartes en cas d'égalité
 * de valeur faciale, ainsi que d'un symbole d'affichage.
 */
public enum Couleur {
    PIQUE(4, "♠"),
    TREFLE(3, "♣"),
    CARREAU(2, "♦"),
    COEUR(1, "♥"),
    JOKER(0, "J");

    /**
     * Force relative de la couleur.
     */
    public final int force;

    /**
     * Symbole d'affichage associé à la couleur (p. ex. ♠, ♣, ♦, ♥, ou "J" pour le Joker).
     */
    public final String symbole;

    /**
     * Construit une constante de l'énumération avec sa force et son symbole
     *
     * @param force   force relative de la couleur
     * @param symbole symbole d'affichage
     */
    Couleur(int force, String symbole) {
        this.force = force;
        this.symbole = symbole;
    }
}