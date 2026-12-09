package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;

import java.util.Objects;

/**
 * Provides general information about one player.
 * <p>
 * Includes only information visible to other players.
 *
 * @param name      player's name; must not be {@code null}
 * @param color     player's color, used for identification; must not be {@code null}
 * @param money     how much money this player owns (can be negative)
 * @param cardCount number of cards the player has; must be non-negative
 */
public record PlayerInfo(
        String name,
        PlayerColor color,
        long money,
        int cardCount
) {
    /**
     * Creates general information about a player.
     *
     * @param name      player's name; must not be {@code null}
     * @param color     player's color, used for identification; must not be {@code null}
     * @param money     how much money this player owns (can be negative)
     * @param cardCount number of cards the player has; must be non-negative
     */
    public PlayerInfo {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(color, "color must not be null");
        if (cardCount < 0) {
            throw new IllegalArgumentException("cardCount must not be negative");
        }
    }
}
