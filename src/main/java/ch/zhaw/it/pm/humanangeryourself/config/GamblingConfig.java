package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Configures gambling outcome weights and the range of money amounts.
 *
 * @param winWeight        relative weight of the outcome "win money"; must be non-negative
 * @param lossWeight       relative weight of the outcome "lose money"; must be non-negative
 * @param cardWeight       relative weight of the outcome "receive a card"; must be non-negative; at least one of the
 *                         three outcome weights must be greater than zero
 * @param amountUpperBound exclusive upper bound for money amounts; must be greater than {@code amountLowerBound}
 * @param amountLowerBound inclusive lower bound for money amounts; must be non-negative; must be less than
 *                         {@code amountUpperBound}
 */
public record GamblingConfig(
        int winWeight,
        int lossWeight,
        int cardWeight,
        long amountUpperBound,
        long amountLowerBound
        // Map<CardType, Integer> cardWeights
) {
    /**
     * Validates the gambling outcome weights and money amount bounds.
     *
     * @param winWeight        relative weight of the outcome "win money"; must be non-negative
     * @param lossWeight       relative weight of the outcome "lose money"; must be non-negative
     * @param cardWeight       relative weight of the outcome "receive a card"; must be non-negative; at least one of the
     *                         three outcome weights must be greater than zero
     * @param amountUpperBound exclusive upper bound for money amounts; must be greater than {@code amountLowerBound}
     * @param amountLowerBound inclusive lower bound for money amounts; must be non-negative; must be less than
     *                         {@code amountUpperBound}
     */
    public GamblingConfig {
        if (winWeight < 0 || lossWeight < 0 || cardWeight < 0
                || (long) winWeight + lossWeight + cardWeight == 0
                || amountLowerBound < 0 || amountUpperBound <= amountLowerBound) {
            throw new IllegalArgumentException("Invalid GamblingConfig");
        }
    }

    /**
     * Returns the default gambling configuration, with relative weights corresponding to a 48% chance to win money,
     * a 32% chance to lose money and a 20% chance to receive a card.
     *
     * @return the default configuration
     */
    public static GamblingConfig defaults() {
        return new GamblingConfig(48, 32, 20, 100000, 1000);
    }
}
