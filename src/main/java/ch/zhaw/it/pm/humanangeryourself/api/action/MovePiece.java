package ch.zhaw.it.pm.humanangeryourself.api.action;

/**
 * Represents the action where a player moves one of their pieces after rolling the die.
 *
 * @param startTile  id of the tile where the piece is standing; resolved when the action is handled.
 *                   This does not uniquely identify the piece, but pieces with the same color and position
 *                   are indistinguishable, so a unique piece id is not required
 * @param targetTile id of the tile where the piece will move; resolved when the action is handled
 */
public record MovePiece(
        int startTile,
        int targetTile
) implements Action { }
