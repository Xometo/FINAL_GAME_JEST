package modele;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.Serializable;




/**
 * Représente un joueur (humain ou IA).

 * Un joueur possède une main (cartes temporairement en main au début du tour),
 * un « jest » (collection de cartes gagnées au fil des tours) et publie à chaque
 * tour une offre composée d’une carte visible et d’une carte cachée.

 * Selon son type, le joueur peut être contrôlé par un humain (saisie au clavier)
 * ou par une stratégie d’IA implémentant l’interface Strategie.
 * Cette classe est sérialisable pour permettre la sauvegarde de parties.
 */
public class Joueur implements Serializable {
    /** Nom affiché du joueur. */
    private String nom;
    /** Indique si le joueur est contrôlé par un humain (true) ou par une IA (false). */
    private boolean estHumain;
    /** Cartes actuellement en main (servant à composer l'offre au début du tour). */
        private List<Carte> main = new ArrayList<>();
    /** Cartes collectées par le joueur au fil de la partie (son « jest »). */
        private List<Carte> jest = new ArrayList<>();
    /** Offre créée pour le tour en cours (peut être null en dehors de la phase d’offre). */
        private Offre offreActuelle;
    /** Stratégie utilisée pour les décisions automatiques lorsque le joueur n’est pas humain. */
        private Strategie strategie;

    //Constructeur
    /**
     * Crée un joueur.
     *
     * @param nom        le nom affiché du joueur
     * @param estHumain  true si le joueur est contrôlé par un humain, false pour une IA
     * @param strategie  la stratégie employée si le joueur n’est pas humain (peut être ignorée pour un humain)
     */
    public Joueur(String nom, boolean estHumain, Strategie strategie) {
        this.nom = nom;
        this.estHumain = estHumain;
        this.strategie = strategie;
    }
    //Getters et Setters

    /**
         * Ajoute des cartes à la main du joueur (distribution en début de tour).
         *
         * @param cartes cartes distribuées par la pioche
         */
        public void recevoirCartes(List<Carte> cartes) {
        main.addAll(cartes);
    }

    /**
         * Accède aux cartes actuellement en main du joueur.
         *
         * @return la liste représentant la main du joueur
         */
        public List<Carte> getMain() {
        return main;
    }

    /**
         * Accède aux cartes gagnées par le joueur : son « jest ».
         *
         * @return la liste des cartes actuellement dans le jest du joueur
         */
        public List<Carte> getJest() {
        return jest;
    }

    /**
         * Nom affiché de ce joueur.
         *
         * @return le nom du joueur
         */
        public String getNom() {
        return nom;
    }

    /**
         * Offre actuellement publiée par le joueur pour le tour en cours.
         *
         * @return l’offre en cours, ou null si aucune offre n’est active
         */
        public Offre getOffreActuelle() {
        return offreActuelle;
    }


    /**
     * Crée l’offre du joueur pour le tour courant.
     
     * Si le joueur est humain, une interaction console lui permet de choisir laquelle des deux cartes
     * sera face cachée. Si le joueur est contrôlé par l’IA, la stratégie associée décide de la
     * répartition visible/cachée. Dans tous les cas, les deux cartes ne sont plus dans la main et sont
     * placées dans l’offre.

     * @return l’offre nouvellement créée pour ce joueur
     */
    public Offre creerOffre() {

        // Si le joueur est humain on lui demande directement son choix
        if (estHumain) {

            // Scanner utilisé pour lire les entrées clavier du joueur
            Scanner sc = new Scanner(System.in);

            System.out.println("\n--- " + this.nom + ", à vous de jouer ---");

            // Affiche les deux cartes en main avec un numéro
            System.out.println("Votre main: 1: " + main.get(0) + " | 2: " + main.get(1));

            int choix = -1;

            // Boucle jusqu'à obtenir une réponse valide (1 ou 2)
            while (choix != 1 && choix != 2) {
                System.out.print("Quelle carte mettre FACE CACHÉE ? (1 ou 2) : ");
                try {
                    // lit la saisie clavier et la convertit en entier
                    choix = Integer.parseInt(sc.nextLine());
                } catch (Exception e) {
                }
            }

            Carte cachee;
            Carte visible;

            if (choix == 1) {
                cachee = main.get(0);
                visible = main.get(1);
            } else {
                cachee = main.get(1);
                visible = main.get(0);
            }

            // La main est vidée car les deux cartes sont maintenant dans l'offre
            main.clear();

            // Création de l’offre du joueur
            this.offreActuelle = new Offre(visible, cachee, this);

        } else {
            // Si ce n’est pas un humain, c’est la stratégie du bot qui choisit l’offre
            this.offreActuelle = strategie.faireOffre(this);


            main.clear();
        }

        // Retourne l’offre nouvellement créée
        return this.offreActuelle;
    }


    /**
     * Choisit une carte à prendre parmi les offres disponibles lors de la phase de prise.

     * - Joueur humain: une interaction console lui permet de choisir l’offre cible puis
     *   s’il prend la carte visible ou la carte cachée.
     * - Joueur IA: délègue la décision à la stratégie associée.
     *
     * @param offresDisponibles liste d’offres proposées ce tour (peut contenir des offres incomplètes)
     * @return la carte retirée d’une offre adverse et ajoutée au jest, ou null si aucun choix possible
     */
    public Carte choisirOffre(List<Offre> offresDisponibles) {
        if (estHumain) {
            Scanner sc = new Scanner(System.in);

            // Filtrer les offres valides (complètes et non possédées par le joueur)
            List<Offre> valides = new ArrayList<>();
            for (Offre o : offresDisponibles) {
                if (o.estComplete() && o.getProprietaire() != this) {
                    valides.add(o);
                }
            }

            if (valides.isEmpty()) return null;

            System.out.println("\n---"+ this.nom + "  À VOUS DE CHOISIR ---");
            for (int i = 0; i < valides.size(); i++) {
                Offre o = valides.get(i);
                System.out.println(" [" + i + "] " + o.getProprietaire().getNom() +  " : Visible " + o.getCarteVisible() + " | Cachée [?]");
            }

            // Choix de l'offre
            int idx = -1;
            while (idx < 0 || idx >= valides.size()) {
                System.out.print("Numéro de l'offre à piller : ");
                if (sc.hasNextInt()) {
                    idx = sc.nextInt();
                } else {
                    sc.next(); // ignorer entrée invalide
                }
            }

            // Choix de la carte
            int choixC = 0;
            while (choixC != 1 && choixC != 2) {
                System.out.print("Prendre Visible (1) ou Cachée (2) ? : ");
                if (sc.hasNextInt()) {
                    choixC = sc.nextInt();
                } else {
                    sc.next(); // ignorer entrée invalide
                }
            }

            // Retirer la carte choisie et la retourner
            Carte c = valides.get(idx).retirerCarte(choixC == 1);
            System.out.println("-> Vous avez pris : " + c);
            return c;

        } else {
            // Stratégie automatique
            return strategie.choisirCarte(this, offresDisponibles);
        }
    }


    /**
         * Récupère automatiquement la carte visible de sa propre offre lorsque les règles l’imposent
         * (par exemple s’il ne reste plus qu’une offre, la sienne, encore complète).
         * N’ajoute la carte au jest que si l’offre est complète au moment de l’appel.
         */
        public void recupererSaPropreOffre() {
        if (offreActuelle != null && offreActuelle.estComplete()) {
            Carte c = offreActuelle.retirerCarte(true);
            ajouterAuJest(c);
        }
    }

    /**
         * Ajoute une carte au jest du joueur.
         *
         * @param c la carte à ajouter (non nulle)
         */
        public void ajouterAuJest(Carte c) {
        jest.add(c);
    }

    // Utilisation du Visitor
    /**
     * Accepte un visiteur de score et délègue le calcul/traitement au visiteur.
     *
     * @param v visiteur chargé d’évaluer ce joueur
     * @return la valeur entière renvoyée par le visiteur
     */
    public int accept(VisitorScore v) {
        return v.visit(this);
    }
}