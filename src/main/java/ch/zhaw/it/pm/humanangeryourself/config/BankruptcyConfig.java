package ch.zhaw.it.pm.humanangeryourself.config;

import ch.zhaw.it.pm.humanangeryourself.domain.model.TileType;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Defines settings for handling player bankruptcy.
 *
 * @param resetMoneyTo            amount to reset a player's money to; empty to use the default starting amount; must not
 *                                be {@code null}
 * @param clearCards              whether bankruptcy clears the player's cards
 * @param clearProperties         whether bankruptcy clears the player's properties
 * @param numPiecesToSendBackHome number of pieces to send back home; must be non-negative
 * @param tilesToNotResetPiecesOn tile types on which pieces are not reset during bankruptcy; must not be {@code null};
 *                                must not contain {@code null} elements
 */
public record BankruptcyConfig(
        Optional<Long> resetMoneyTo,
        boolean clearCards,
        boolean clearProperties,
        int numPiecesToSendBackHome,
        Set<TileType> tilesToNotResetPiecesOn
) {
    /**
     * Validates the bankruptcy settings and stores an immutable copy of the tile types exempt from piece resets.
     *
     * @param resetMoneyTo            amount to reset a player's money to; empty to use the default starting amount; must
     *                                not be {@code null}
     * @param clearCards              whether bankruptcy clears the player's cards
     * @param clearProperties         whether bankruptcy clears the player's properties
     * @param numPiecesToSendBackHome number of pieces to send back home; must be non-negative
     * @param tilesToNotResetPiecesOn tile types on which pieces are not reset during bankruptcy; must not be
     *                                {@code null}; must not contain {@code null} elements
     */
    public BankruptcyConfig {
        Objects.requireNonNull(resetMoneyTo, "resetMoneyTo must not be null");
        if (numPiecesToSendBackHome < 0) {
            throw new IllegalArgumentException("numPiecesToSendBackHome must be non-negative");
        }
        Objects.requireNonNull(tilesToNotResetPiecesOn, "tilesToNotResetPiecesOn must be present");
        tilesToNotResetPiecesOn = Set.copyOf(tilesToNotResetPiecesOn);
    }

    /**
     * Creates a configuration with the default values.
     *
     * @return a new {@code BankruptcyConfig} with default values
     */
    public static BankruptcyConfig defaults() {
        return new BankruptcyConfig(Optional.empty(), true, true,
                1, Set.of());
    }

    /**
     * Returns the amount of money to reset to, or the default starting amount if not specified.
     *
     * @param defaultStartingAmount the default starting amount to use if {@code resetMoneyTo} is empty
     * @return the amount of money to reset to, or the default starting amount if not specified
     */
    public long getResetMoneyToOrDefault(long defaultStartingAmount) {
        return resetMoneyTo.orElse(defaultStartingAmount);
    }

    /**
     * Returns whether pieces on the given tile type are eligible to be sent home during bankruptcy.
     *
     * @param tileType tile type to check; must not be {@code null}
     * @return {@code true} if pieces on this tile type are eligible to be sent home; {@code false} if they are exempt
     */
    public boolean isTileTypeResettable(TileType tileType) {
        Objects.requireNonNull(tileType, "tileType must not be null");
        return !tilesToNotResetPiecesOn.contains(tileType);
    }
}
