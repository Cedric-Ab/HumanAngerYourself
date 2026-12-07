package ch.zhaw.it.pm.humanangeryourself.api;

import java.util.Objects;

/**
 * Represents the name and color of a player as entered before the game starts.
 *
 * @param name  name entered by the player; must not be {@code null}
 * @param color color assigned to the player; must not be {@code null}
 */
public record PlayerSetup(String name, PlayerColor color) {
    /**
     * Creates a player setup.
     *
     * @param name  name entered by the player; must not be {@code null}
     * @param color color assigned to the player; must not be {@code null}
     */
    public PlayerSetup {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(color, "color must not be null");
    }
}
