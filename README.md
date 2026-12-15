# Jest : jeu de cartes en Java

Implémentation en console du jeu de cartes **Jest**, pour 3 ou 4 joueurs, humains ou contrôlés par l'ordinateur. Projet de programmation orientée objet en Java.

## Fonctionnalités

- Parties de 3 ou 4 joueurs, avec n'importe quelle répartition entre humains et IA
- Deux niveaux d'IA : facile et difficile
- Trophées tirés en début de partie et attribués en fin de partie selon leur condition (carte la plus haute ou la plus basse d'une couleur, majorité d'une valeur, détenteur du Joker, meilleur Jest)
- Trois variantes de comptage des points : classique, minimaliste et inversée
- Extension Joker, qui ajoute des jokers à la pioche
- Sauvegarde d'une partie en cours et reprise ultérieure

## Conception

Le projet s'appuie sur plusieurs patrons de conception :

| Patron | Classes | Rôle |
|---|---|---|
| Singleton | `Partie` | Une seule partie en cours, ce qui simplifie la sauvegarde et le chargement |
| Strategy | `Strategie`, `StrategieFacile`, `StrategieDifficile` | Comportement interchangeable des joueurs IA |
| Visitor | `VisitorScore`, `CalculateurScore` | Calcul des scores, étendu par les variantes de règles |

La sauvegarde repose sur la sérialisation Java (`SauvegardeManager`).

## Structure

```
src/
├── JestGame.java                  # Point d'entrée : menu nouvelle partie / chargement
├── modele/                        # Cartes, pioche, joueurs, tours, offres, scores, IA
└── fonctionnalite_supplementaire/ # Variantes, extension Joker, sauvegarde
```

## Lancer le jeu

Prérequis : un JDK 8 ou plus récent.

```bash
javac -d out $(find src -name "*.java")
java -cp out JestGame
```
