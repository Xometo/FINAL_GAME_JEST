package modele;


import fonctionnalite_supplementaire.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.Serializable;

/**
 * Composant principal d'une partie de Jest.
 
 * Cette classe gère le cycle de vie complet d'une partie:
 * - configuration initiale (choix des variantes/extensions et création des joueurs),
 * - déroulement des tours (distribution, offres, prises) en s'appuyant sur la classe Tour,
 * - fin de partie (attribution des trophées et calcul des scores via le visiteur de score).

 * Partie est implémentée comme un singleton simple afin de faciliter la sauvegarde/chargement
 * et l'accès global à l'état courant de la partie.
 */
public class Partie implements Serializable{
    /** Instance unique de la partie (pattern Singleton). */
    private static Partie instance;
    /** Liste ordonnée des joueurs de la partie. */
    private List<Joueur> joueurs;
    /** Pioche commune utilisée pendant toute la partie. */
    private Pioche pioche;
    /** Cartes trophées révélées en début de partie et attribuées en fin. */
    private List<Carte> trophees;
    /** Visiteur chargé de calculer/afficher les scores (variante possible). */
    private VisitorScore calculateurScore;

    /**
     * Constructeur privé du singleton.
     * Initialise les listes, la pioche et le calculateur de score par défaut.
     */
    private Partie() {
        joueurs = new ArrayList<>();
        pioche = new Pioche();
        trophees = new ArrayList<>();
        calculateurScore = new CalculateurScore();
    }

    /**
     * Remplace l'instance unique de Partie (utile lors du chargement depuis une sauvegarde).
     *
     * @param partieChargee instance désérialisée qui devient la nouvelle partie courante
     */
    public static void setInstance(Partie partieChargee) {
        instance = partieChargee;
    }

    /**
     * Accède à l'instance unique de Partie.
     * Crée une nouvelle instance si aucune n'existe encore.
     *
     * @return l'instance courante de Partie
     */
    public static Partie getInstance() {
        if (instance == null) instance = new Partie();
        return instance;
    }

    /**
     * Configure une nouvelle partie en interagissant avec l'utilisateur.
     * Étapes:
     * - choix de la variante de score (classique, minimaliste, inversée),
     * - choix d'une éventuelle extension (ex: ajouts de jokers),
     * - saisie du nombre de joueurs et de la répartition humains/IA,
     * - création des joueurs et mélange de la pioche,
     * - révélation des deux cartes trophées du dessus de la pioche.
     */
    public void setup() {
        Scanner sc = new Scanner(System.in);
        // --- Choix de la Variante de règles (Score) ---
        System.out.println("\n--- CHOIX DES RÈGLES ---");
        System.out.println("1. Classique");
        System.out.println("2. Minimaliste (Somme simple)");
        System.out.println("3. Inversée (Le plus petit gagne)");
        System.out.print("Votre choix : ");
        String choixVar = sc.nextLine();

        if (choixVar.equals("2")) {
            this.calculateurScore = new VarianteMinimaliste();
        } else if (choixVar.equals("3")) {
            this.calculateurScore = new VarianteInversee();
        } else {
            this.calculateurScore = new CalculateurScore();
        }

        // --- Choix de l'extension ---
        System.out.println("\n--- EXTENSIONS ---");
        System.out.println("1. Aucune");
        System.out.println("2. Extension Joker (Ajoute des jokers)");
        System.out.print("Votre choix : ");
        if (sc.nextLine().equals("2")) {
            Extension ext = new ExtensionJoker();
            ext.modifierPioche(this.pioche);
        }

        System.out.println("=== CONFIGURATION JEST ===");
        int nbJoueurs = 0;
        while(nbJoueurs < 3 || nbJoueurs > 4) {
            System.out.print("Nombre de joueurs (3 ou 4) : ");
            try {
                nbJoueurs = Integer.parseInt(sc.nextLine());
            }
            catch(Exception e){}
        }

        int nbHumains = -1;
        while(nbHumains < 0 || nbHumains > nbJoueurs) {
            System.out.print("Nombre de joueurs HUMAINS (0-" + nbJoueurs + ") : ");
            try {
                nbHumains = Integer.parseInt(sc.nextLine());
            }
            catch(Exception e){}
        }

        pioche.melanger();

        for (int i = 1; i <= nbHumains; i++) {
            System.out.print("Nom du Joueur " + i + " : ");
            joueurs.add(new Joueur(sc.nextLine(), true, null));
        }
        for (int i = 1; i <= (nbJoueurs - nbHumains); i++) {
            System.out.print("Niveau IA " + i + " (1=Easy, 2=Hard) : ");
            String lvl = sc.nextLine();
            Strategie s;
            if (lvl.equals("2")) {
                s = new StrategieDifficile();
            } else {
                s = new StrategieFacile();
            }
            joueurs.add(new Joueur("Bot_" + i, false, s));
        }

        trophees.addAll(pioche.distribuer(2));
        System.out.println("\n=== TROPHÉES EN JEU ===");
        for(Carte t : trophees){
            System.out.println("🏆 " + t.toStringTrophe());
        }
    }

    /**
     * Lance le déroulement de la partie jusqu'à l'épuisement de la pioche.

     * Crée un nouvel objet Tour à chaque itération, gère l'éventuelle sauvegarde
     * et conclut par l'écran de fin de partie (trophées, scores, vainqueur).
     */
    public void jouer() {
        int numTour = 1;

        // La condition de boucle reste la même : tant qu'il y a des cartes ou que c'est le premier tour
        while (pioche.estVide()!=true || numTour == 1) {
            demanderSauvegarde();

            // On instancie un Tour et on le laisse gérer la logique
            Tour tourActuel = new Tour(numTour, joueurs, pioche);
            tourActuel.jouer();

            // Si après le tour la pioche est vide, on arrête
            if (pioche.estVide()) break;

            numTour++;
        }
        finDePartie();
    }
    /**
     * Propose à l'utilisateur de sauvegarder et quitter la partie en cours.

     * Si l'utilisateur répond positivement, l'état de l'objet Partie (singleton) est
     * sérialisé via SauvegardeManager, puis l'application est terminée.
     */
    public void demanderSauvegarde() {
        System.out.println("Voulez-vous sauvegarder et quitter ? (o/n)");
        Scanner sc = new Scanner(System.in);
        if (sc.nextLine().equalsIgnoreCase("o")) {
            SauvegardeManager.sauvegarder(this);
            System.exit(0);
        }
    }



    /**
     * Termine la partie: récupère les offres restantes, affiche le détail des scores,
     * attribue les trophées selon leurs conditions, puis annonce les résultats finaux.
     */
    private void finDePartie() {
        System.out.println("\n=== FIN DE PARTIE ===");
        for (Joueur j : joueurs) j.recupererSaPropreOffre();

        // 1. AFFICHAGE DÉTAILLÉ DES SCORES (Utilisation du Visitor)
        System.out.println("\n--- 1. DÉTAIL DES SCORES BRUTS (SANS TROPHÉES) ---");
        for (Joueur j : joueurs) {
            calculateurScore.afficherDetails(j);
        }

        // 2. ATTRIBUTION DES TROPHÉES
        System.out.println("\n--- 2. ATTRIBUTION DES TROPHÉES ---");
        for (Carte t : trophees) {
            Joueur gagnant = resolverTrophie(t);
            if (gagnant == null) {
                System.out.println("Trophée " + t.toStringTrophe() + " -> Condition non remplie, donné au Meilleur Jest.");
                gagnant = resolverTrophie(new Carte(Couleur.JOKER, Valeur.JOKER, ConditionTrophee.BEST_JEST));
            }

            if (gagnant != null) {
                System.out.println("🏆 " + t.toStringTrophe() + " -> GAGNÉ PAR " + gagnant.getNom());
                gagnant.ajouterAuJest(t);
            }
        }

        // 3. SCORES FINAUX
        System.out.println("\n--- 3. RÉSULTATS FINAUX ---");
        Joueur vainqueur = null;
        int max = Integer.MIN_VALUE;
        for (Joueur j : joueurs) {
            int s = j.accept(calculateurScore);
            System.out.println(j.getNom() + " : " + s + " pts");
            if (s > max) { max = s; vainqueur = j; }
        }
        System.out.println("\n👑👑👑 VICTOIRE : " + (vainqueur!=null ? vainqueur.getNom().toUpperCase() : "Personne") + " 👑👑👑");
    }

    /**
     * Détermine le joueur qui remporte un trophée donné selon sa condition.
     *
     * @param t carte trophée dont on évalue la condition
     * @return le joueur gagnant, ou null si aucune condition n'est remplie
     */
    private Joueur resolverTrophie(Carte t) {
        switch (t.getConditionTrophee()) {
            case HIGHEST_SPADE: return trouverExtremum(Couleur.PIQUE, true);
            case LOWEST_SPADE: return trouverExtremum(Couleur.PIQUE, false);
            case HIGHEST_CLUB: return trouverExtremum(Couleur.TREFLE, true);
            case LOWEST_CLUB: return trouverExtremum(Couleur.TREFLE, false);
            case HIGHEST_HEART: return trouverExtremum(Couleur.COEUR, true);
            case LOWEST_HEART: return trouverExtremum(Couleur.COEUR, false);
            case HIGHEST_DIAMOND: return trouverExtremum(Couleur.CARREAU, true);
            case LOWEST_DIAMOND: return trouverExtremum(Couleur.CARREAU, false);
            case MAJORITY_TWO: return trouverMajorite(2);
            case MAJORITY_THREE: return trouverMajorite(3);
            case MAJORITY_FOUR: return trouverMajorite(4);
            case JOKER_HOLDER:
                for(Joueur j : joueurs) for(Carte c : j.getJest()) if(c.getCouleur() == Couleur.JOKER) return j;
                return null;
            case BEST_JEST: return trouverMeilleurJest(false);
            case BEST_JEST_NO_JOKER: return trouverMeilleurJest(true);
            default: return null;
        }
    }

    /**
     * Recherche, pour une couleur donnée, le joueur possédant la
     * carte la plus forte ou la plus faible valeur faciale dans son jest.
     *
     * @param c couleur recherchée
     * @param max true pour la plus haute valeur, false pour la plus basse
     * @return le joueur correspondant, ou null s'il n'existe pas de carte de cette couleur
     */
    private Joueur trouverExtremum(Couleur c, boolean max) {
        Joueur best = null;
        int val = max ? -1 : 99;
        for (Joueur j : joueurs) {
            for (Carte card : j.getJest()) {
                if (card.getCouleur() == c) {
                    if (max) { if (card.getValeurFaciale() > val) { val = card.getValeurFaciale(); best = j; } }
                    else { if (card.getValeurFaciale() < val) { val = card.getValeurFaciale(); best = j; } }
                }
            }
        }
        return best;
    }

    /**
     * Détermine le joueur ayant la majorité de cartes d'une valeur faciale donnée.
     * En cas d'égalité de comptage, départage par la couleur la plus forte rencontrée parmi ces cartes.
     *
     * @param v valeur faciale ciblée (ex: 2, 3, 4)
     * @return le joueur majoritaire, ou null si personne ne possède cette valeur
     */
    private Joueur trouverMajorite(int v) {
        Joueur best = null;
        int maxCount = -1;
        int maxSuit = -1;
        for (Joueur j : joueurs) {
            int count = 0;
            int suit = -1;
            for (Carte c : j.getJest()) {
                if (c.getValeurFaciale() == v) {
                    count++;
                    if (c.getCouleur().force > suit) suit = c.getCouleur().force;
                }
            }
            if (count > maxCount) { maxCount = count; best = j; maxSuit = suit; }
            else if (count == maxCount && count > 0 && suit > maxSuit) { best = j; maxSuit = suit; }
        }
        return best;
    }

    /**
     * Retourne le joueur ayant le meilleur score de jest selon le calculateur courant.

     *
     * @param noJoker si true, les joueurs ayant un Joker sont ignorés
     * @return le joueur au meilleur score, ou null si aucun candidat valide
     */
    private Joueur trouverMeilleurJest(boolean noJoker) {
        Joueur best = null;
        int max = Integer.MIN_VALUE;
        for (Joueur j : joueurs) {
            if (noJoker && j.getJest().stream().anyMatch(c -> c.getCouleur() == Couleur.JOKER)) continue;
            int s = j.accept(calculateurScore);
            if (s > max) { max = s; best = j; }
        }
        return best;
    }
}