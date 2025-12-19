package modele;


import java.util.List;
import java.io.Serializable;

/**
 * Contrat de stratégie pour les joueurs (humains ou IA) du jeu Jest.

 * Une stratégie définit deux décisions majeures à chaque tour: *
 * Construire une offre à partir des cartes en main (une carte visible, une carte cachée).
 * Choisir une carte à récupérer parmi les offres encore disponibles)
 *
 * Cette interface est sérialisable afin de permettre la sauvegarde de parties en cours.
 */
interface Strategie extends Serializable {
    /**
     * Construit l'offre (une carte visible et une carte cachée) à partir de la main du joueur.
     *
     * @param joueur le joueur pour lequel l'offre est créée (non nul)
     * @return une nouvelle offre associée au joueur
     * @throws IndexOutOfBoundsException si la main ne contient pas au moins deux cartes
     */
    Offre faireOffre(Joueur joueur);

    /**
     * Choisit une carte à prendre parmi les offres disponibles pendant la phase de prise.
     *
     * @param joueur le joueur qui effectue le choix (non nul)
     * @param offresDisponibles la liste d'offres publiée pour ce tour (peut contenir des offres incomplètes)
     * @return la carte choisie et retirée d'une offre, ou null si aucun choix n'est possible
     */
    Carte choisirCarte(Joueur joueur, List<Offre> offresDisponibles);
}