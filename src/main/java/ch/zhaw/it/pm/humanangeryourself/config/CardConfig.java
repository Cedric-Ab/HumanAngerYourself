package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Holds the configurable values for the card mechanics of the game.
 * <p>
 * This is an immutable configuration record. Use {@link #defaults()} to obtain
 * the standard game settings.
 *
 * @param maxHandSize maximum number of cards a player can hold
 * @param jackpot     the amount awarded when a jackpot card is drawn
 * @param charity     the amount deducted when a charity card is drawn
 */
public record CardConfig(
        int maxHandSize,
        int jackpot,
        int charity
) {
    /**
     * Validates the configuration values.
     *
     * @throws IllegalArgumentException if a value is negative or a limit is below 1
     */
    public CardConfig {
        if (maxHandSize < 1 || jackpot < 0 || charity > 0) {
            throw new IllegalArgumentException("CardConfig invalid");
        }
    }

    /**
     * Creates a {@code CardConfig} with the default game settings.
     * <p>
     * The defaults are a jackpot of 250,000, a charity of -150,000 and a maximum hand size of 10 cards.
     *
     * @return a new {@code CardConfig} containing the default values
     */
    public static CardConfig defaults() {
        return new CardConfig(10, 250000, -150000);
    }
}
