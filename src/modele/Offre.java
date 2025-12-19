package modele;

import java.io.Serializable;

/**
 * Représente l'offre d'un joueur pendant un tour de Jest.

 * Une offre est composée de deux cartes provenant de la main du joueur:
 * - une carte visible (consultable par tous),
 * - une carte cachée (connue uniquement du propriétaire jusqu'à ce qu'elle soit prise).

 * Pendant la phase de prise les autres joueurs peuvent récupérer soit la carte visible,
 * soit la carte cachée d'une offre complète (deux cartes). Une fois l'une des deux cartes
 * prise, l'offre devient incomplète et la carte restante pourra être remise dans la pioche
 * à la fin du tour.

 * Cette classe est sérialisable pour permettre la sauvegarde/chargement de partie.
 */
class Offre implements Serializable {
    /** Carte visible de l'offre (peut devenir null après retrait). */
    private Carte carteVisible;
    /** Carte cachée de l'offre (peut devenir null après retrait). */
    private Carte carteCachee;
    /** Joueur propriétaire de cette offre. */
    private Joueur proprietaire;

    /**
     * Crée une offre à partir de deux cartes et d'un propriétaire.
     *
     * @param visible       la carte visible (peut être null si l'offre est déjà partiellement vidée)
     * @param cachee        la carte cachée (peut être null si l'offre est déjà partiellement vidée)
     * @param proprietaire  le joueur à qui appartient l'offre (non nul)
     */
    public Offre(Carte visible, Carte cachee, Joueur proprietaire) {
        this.proprietaire = proprietaire;
        this.carteVisible = visible;
        this.carteCachee = cachee;
    }

    /**
     * Retourne la carte visible de l'offre.
     *
     * @return la carte visible, ou null si elle a déjà été prise
     */
    public Carte getCarteVisible() {
        return carteVisible;
    }

    /**
     * Donne la carte encore présente dans l'offre si l'autre a été retirée.
     *
     * @return la carte restante (visible ou cachée), ou null si l'offre est vide
     */
    public Carte getCarteRestante() {
        if (carteVisible != null) {
            return carteVisible;
        } else {
            return carteCachee;
        }
    }

    /**
     * Retourne le propriétaire de l'offre.
     *
     * @return le joueur propriétaire
     */
    public Joueur getProprietaire() {
        return proprietaire;
    }

    /**
     * Indique si l'offre contient encore ses deux cartes.
     *
     * @return true si la carte visible et la carte cachée sont présentes; false sinon
     */
    public boolean estComplete() {
        if (carteVisible != null && carteCachee != null) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Retire et retourne une carte de l'offre.
     *
     * @param prendreVisible si true, tente de retirer la carte visible; sinon, retire la carte cachée
     * @return la carte retirée (visible ou cachée). Si la carte demandée n'est plus disponible,
     *         la carte restante (cachée) est retirée.
     */
    public Carte retirerCarte(boolean prendreVisible) {
        Carte c;
        if (prendreVisible && carteVisible != null) {
            c = carteVisible;
            carteVisible = null;
        } else {
            c = carteCachee;
            carteCachee = null;
        }
        return c;
    }
}