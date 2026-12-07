package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Holds the configurable values for the card mechanics of the game.
 *
 * <p>This is an immutable configuration record. Use {@link #defaults()} to obtain
 * the standard game settings.</p>
 *
 * @param jackpot the amount awarded when a jackpot card is drawn; must be non-negative
 * @param charity the amount deducted when a charity card is drawn; must be non-negative
 */
public record CardConfig(
        int jackpot,
        int charity
) {
    /**
     * Creates card settings.
     *
     * @param jackpot the amount awarded when a jackpot card is drawn; must be non-negative
     * @param charity the amount deducted when a charity card is drawn; must be non-negative
     */
    public CardConfig {
        if (jackpot < 0 || charity < 0) {
            throw new IllegalArgumentException("Card amounts must be non-negative");
        }
    }

    /**
     * Creates a {@code CardConfig} with the default game settings.
     * <p>
     * The defaults are a jackpot of 250,000 and a charity deduction of 150,000.
     *
     * @return a new {@code CardConfig} containing the default values
     */
    public static CardConfig defaults() {
        return new CardConfig(250000, 150000);
    }
}
