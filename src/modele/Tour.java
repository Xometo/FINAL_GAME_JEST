package modele;
import modele.Carte;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Représente un tour de jeu de Jest.

 * Un tour se déroule en plusieurs phases:
 *
 *   Distribution: chaque joueur reçoit des cartes depuis la pioche.</li>
 *   Création des offres: chaque joueur compose une offre avec une carte visible et une carte cachée.
 *   Phase de prise: dans un ordre déterminé, les joueurs choisissent une carte dans les offres disponibles.
 *   Nettoyage: les cartes restantes des offres sont remises dans la pioche (si elle n'est pas vide).

 * Cette classe orchestre ces étapes pour un numéro de tour donné et un ensemble de joueurs.
 */
public class Tour {
    /** Numéro (index) du tour courant, à partir de 1. */
    private int numero;
    /** Liste ordonnée des joueurs participant à la partie. */
    private List<Joueur> joueurs;
    /** Référence à la pioche utilisée pour distribuer et récupérer les cartes. */
    private Pioche pioche;

    /**
     * Crée un nouveau tour.
     *
     * @param numero numéro du tour (>= 1)
     * @param joueurs joueurs impliqués dans le tour (non nul, non vide)
     * @param pioche pioche commune utilisée durant le tour (non nulle)
     */
    public Tour(int numero, List<Joueur> joueurs, Pioche pioche) {
        this.numero = numero;
        this.joueurs = joueurs;
        this.pioche = pioche;
    }

    /**
         * Lance l'exécution complète du tour en 4 étapes :
     * 1. Distribution des cartes
     * 2. Création des offres
     * 3. Phase de prise
     * 4. Retour des cartes restantes à la pioche
         * <p>

         */
        public void jouer() {
        System.out.println("\n================== TOUR " + numero + " ==================");



        // 1. Distribution des cartes
        for (Joueur j : joueurs) {
            if (pioche.estVide()!=true) {
                // La règle standard est de ne pas distribuer si pas assez de cartes,
                // mais votre code original vérifiait pioche.size() >= 2 globalement.
                // Simplifions en gardant votre logique :
                j.recevoirCartes(pioche.distribuer(2));
            }
        }

        // 2. Création des offres
        List<Offre> offres = new ArrayList<>();
        for (Joueur j : joueurs) {
            // CORRECTION : On vérifie strictement que le joueur a au moins 2 cartes
            // Sinon il ne peut pas faire d'offre (une face visible, une face cachée)
            if (j.getMain().size() >= 2) {
                offres.add(j.creerOffre());
            }
        }

        // 3. Phase de prise (récupération des cartes)
        jouerPhasePrise(offres);

        // 4. Retour des cartes restantes à la pioche
        List<Carte> restes = new ArrayList<>();
        for (Joueur j : joueurs) {
            if (j.getOffreActuelle() != null) {
                Carte r = j.getOffreActuelle().getCarteRestante();
                if (r != null) restes.add(r);
            }
        }
        if (!pioche.estVide()) {
            pioche.ajouterCartes(restes);
        } else {
            System.out.println("La pioche est vide, c'est le dernier tour !");
        }
    }

    /**
         * Exécute la phase de prise: les joueurs, dans un ordre déterminé, choisissent des cartes
         * parmi les offres encore disponibles jusqu'à ce que chacun ait joué une fois.
         *
         * @param offres la liste des offres initialement créées pour ce tour (peut être vide)
         */
        private void jouerPhasePrise(List<Offre> offres) {
        if (offres.isEmpty()) return;

        Joueur joueurActif = determinerPremierJoueur(offres);
        System.out.println(">> Le premier joueur est " + joueurActif.getNom());
        List<Joueur> aJoue = new ArrayList<>();

        // Tant que tout le monde n'a pas joué
        while (aJoue.size() < joueurs.size()) {

            // Règle spéciale : s'il ne reste qu'une offre et qu'elle appartient au joueur actif
            long dispo = offres.stream().filter(Offre::estComplete).count();
            if (dispo == 1 && joueurActif.getOffreActuelle() != null && joueurActif.getOffreActuelle().estComplete()) {
                joueurActif.recupererSaPropreOffre();
                aJoue.add(joueurActif);
                break;
            }

            // Le joueur choisit une carte
            Carte prise = joueurActif.choisirOffre(offres);

            if (prise != null) {
                joueurActif.ajouterAuJest(prise);
                aJoue.add(joueurActif);

                // Déterminer le prochain joueur
                List<Offre> restantes = offres.stream()
                        .filter(o -> !aJoue.contains(o.getProprietaire()) && o.getCarteVisible() != null)
                        .collect(Collectors.toList());

                if (!restantes.isEmpty()) {
                    joueurActif = determinerPremierJoueur(restantes);
                } else {
                    // S'il n'y a plus d'offres "visibles" pour déterminer le suivant, on prend le premier qui n'a pas joué
                    for(Joueur j : joueurs) {
                        if(!aJoue.contains(j)) {
                            joueurActif = j;
                            break;
                        }
                    }
                }
            } else {
                // Cas de sécurité si null est retourné (ex: plus d'offres valides)
                aJoue.add(joueurActif);
            }
        }
    }

    /**
         * Détermine le prochain joueur actif en fonction des cartes visibles des offres.
         * Le joueur associé à l'offre ayant la meilleure carte visible commence.
         * Les jokers sont considérés de valeur faciale 0 pour l'ordre, puis on départage avec la force de la couleur.
         *
         * @param offres offres disponibles et valides pour la comparaison
         * @return le joueur propriétaire de la meilleure offre; si aucune offre valide, le premier joueur de la liste
         */
        private Joueur determinerPremierJoueur(List<Offre> offres) {
        Offre meilleur = null;
        for (Offre o : offres) {
            if (o.getCarteVisible() == null) continue;
            if (meilleur == null || compareCartes(o.getCarteVisible(), meilleur.getCarteVisible()) > 0) {
                meilleur = o;
            }
        }
        // Si aucune offre valide (cas rare), on retourne le premier joueur de la liste par défaut
        return (meilleur != null) ? meilleur.getProprietaire() : joueurs.get(0);
    }


    /**
         * Compare deux cartes selon l'ordre utilisé pour déterminer le premier joueur.

         * Règles de comparaison:
         * - On compare d'abord la valeur faciale; un Joker est considéré comme ayant une valeur 0.
         * - En cas d'égalité de valeur faciale, on départage selon la "force" de la couleur.
         *
         * @param c1 première carte
         * @param c2 seconde carte
         * @return un entier positif si c1 > c2, négatif si c1 < c2, 0 si égalité
         */
        private int compareCartes(Carte c1, Carte c2) {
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
        if (v1 != v2) return v1 - v2;
        return c1.getCouleur().force - c2.getCouleur().force;
    }
}