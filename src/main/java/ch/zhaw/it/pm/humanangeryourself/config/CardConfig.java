package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Holds the configurable values for the card mechanics of the game.
 * <p>
 * This is an immutable configuration record. Use {@link #defaults()} to obtain
 * the standard game settings.
 *
 * @param maxHandSize maximum number of cards a player can hold; TODO
 * @param jackpot     the amount awarded when a jackpot card is drawn; TODO
 * @param charity     the amount deducted when a charity card is drawn; TODO
 */
public record CardConfig(
        int maxHandSize,
        int jackpot,
        int charity
) {
    /**
     * Creates card settings.
     * TODO
     *
     * @param jackpot the amount awarded when a jackpot card is drawn; must be non-negative
     * @param charity the amount deducted when a charity card is drawn; must be non-negative
     */
    public CardConfig {
        if (jackpot < 0 || charity < 0 || maxHandSize < 1) {
            throw new IllegalArgumentException("Card amounts must be non-negative");
        }
    }

    /**
     * Creates a {@code CardConfig} with the default game settings.
     * <p>
     * The defaults are a jackpot of 250,000, a charity of 150,000 and a maximum hand size of 10 cards.
     *
     * @return a new {@code CardConfig} containing the default values
     */
    public static CardConfig defaults() {
        return new CardConfig(10, 250000, 150000);
    }
}
