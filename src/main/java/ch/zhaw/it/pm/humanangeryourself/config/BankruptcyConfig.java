package ch.zhaw.it.pm.humanangeryourself.config;

import ch.zhaw.it.pm.humanangeryourself.domain.model.TileType;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Configuration for handling bankruptcy in the game.
 *
 * @param resetMoneyTo            the amount of money to reset to, if present else the default starting amount should be used
 * @param clearCards              whether to clear the cards of the player
 * @param clearProperties         whether to clear the properties of the player
 * @param numPiecesToSendBackHome the number of pieces to send back home
 * @param tilesToNotResetPiecesOn on which tile type a piece should not be reset when going bankrupt
 */
public record BankruptcyConfig(
        Optional<Long> resetMoneyTo,
        boolean clearCards,
        boolean clearProperties,
        int numPiecesToSendBackHome,
        Set<TileType> tilesToNotResetPiecesOn
) {
    /**
     * Constructs a new {@code BankruptcyConfig} with the specified parameters.
     *
     * @throws IllegalArgumentException if {@code numPiecesToSendBackHome} is negative
     */
    public BankruptcyConfig {
        Objects.requireNonNull(resetMoneyTo, "resetMoneyTo must be present");
        if (numPiecesToSendBackHome < 0) {
            throw new IllegalArgumentException("numPiecesToSendBackHome must be non-negative");
        }
        Objects.requireNonNull(tilesToNotResetPiecesOn, "tilesToNotResetPiecesOn must be present");
        tilesToNotResetPiecesOn = Set.copyOf(tilesToNotResetPiecesOn);
    }

    /**
     * Creates a configuration with the default values.
     *
     * @return a new {@code BankruptcyConfig} with default values.
     */
    public static BankruptcyConfig defaults() {
        return new BankruptcyConfig(Optional.empty(), true, true,
                1, Set.of());
    }

    /**
     * Returns the amount of money to reset to, or the default starting amount if not specified.
     *
     * @param defaultStartingAmount the default starting amount to use if resetMoneyTo is not specified
     * @return the amount of money to reset to, or the default starting amount if not specified
     */
    public long getResetMoneyToOrDefault(long defaultStartingAmount) {
        return resetMoneyTo.orElse(defaultStartingAmount);
    }

    /**
     * Whether the given tile type is one of the tile types that require resetting pieces on bankruptcy.
     *
     * @param tileType the tile type to check
     * @return true if the tile type requires resetting pieces, false otherwise
     */
    public boolean isTileTypeResettable(TileType tileType) {
        Objects.requireNonNull(tileType, "tileType must be present");
        return !tilesToNotResetPiecesOn.contains(tileType);
    }
}
