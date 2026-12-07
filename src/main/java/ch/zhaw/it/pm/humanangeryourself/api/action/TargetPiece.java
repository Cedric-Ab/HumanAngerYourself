package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;

import java.util.Objects;

/**
 * Represents the action where a player targets a piece (their own or an enemy's).
 *
 * @param targetPlayer color of the player whose piece was targeted; must not be {@code null}
 * @param targetTile   id of the tile where the targeted piece is located; resolved when the action is handled
 */
public record TargetPiece(
        PlayerColor targetPlayer,
        int targetTile
) implements Action {
    /**
     * Creates an action that targets a piece.
     *
     * @param targetPlayer color of the player whose piece was targeted; must not be {@code null}
     * @param targetTile   id of the tile where the targeted piece is located; resolved when the action is handled
     */
    public TargetPiece {
        Objects.requireNonNull(targetPlayer, "targetPlayer must not be null");
    }
}
