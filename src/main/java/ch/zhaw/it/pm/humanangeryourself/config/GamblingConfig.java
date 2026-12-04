package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Settings for gambling.
 *
 * @param winWeight        weight of the outcome "win money"
 * @param lossWeight       weight of the outcome "lose money"
 * @param cardWeight       weight of the outcome "receive a card"
 * @param amountUpperBound exclusive upper bound for money amounts
 * @param amountLowerBound inclusive lower bound for money amounts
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
     * Creates a gambling configuration and validates its values.
     *
     * @throws IllegalArgumentException if weights are negative or all zero, or the amount range is invalid
     */
    public GamblingConfig {
        if (winWeight < 0 || lossWeight < 0 || cardWeight < 0
                || (long) winWeight + lossWeight + cardWeight == 0
                || amountLowerBound < 0 || amountUpperBound <= amountLowerBound) {
            throw new IllegalArgumentException("Invalid GamblingConfig");
        }
    }

    /**
     * Returns the default gambling configuration: a 48% chance to win money, a 32% chance to
     * lose money and a 20% chance to receive a card.
     *
     * @return the default configuration
     */
    public static GamblingConfig defaults() {
        return new GamblingConfig(48, 32, 20, 100000, 1000);
    }
}
