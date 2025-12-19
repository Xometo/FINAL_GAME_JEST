package modele;

/**
 * Conditions de trophées possibles dans le jeu Jest (évaluations en fin de partie).
 */
public enum ConditionTrophee {
    HIGHEST_SPADE, LOWEST_SPADE,
    HIGHEST_CLUB, LOWEST_CLUB,
    HIGHEST_HEART, LOWEST_HEART,
    HIGHEST_DIAMOND, LOWEST_DIAMOND,
    MAJORITY_TWO, MAJORITY_THREE, MAJORITY_FOUR,
    BEST_JEST, BEST_JEST_NO_JOKER,
    JOKER_HOLDER
}
