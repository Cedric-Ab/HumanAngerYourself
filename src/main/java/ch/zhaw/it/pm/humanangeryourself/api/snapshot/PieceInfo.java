package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;

import java.util.Objects;

/**
 * Information about a game piece.
 *
 * @param color who owns the piece; must not be {@code null}
 * @param tile  where the piece is located
 */
public record PieceInfo(
        PlayerColor color,
        int tile
) {
    /**
     * Creates information about a game piece.
     *
     * @param color who owns the piece; must not be {@code null}
     * @param tile  where the piece is located
     */
    public PieceInfo {
        Objects.requireNonNull(color, "color must not be null");
    }
}
