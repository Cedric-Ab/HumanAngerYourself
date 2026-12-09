package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;

import java.util.Objects;

/**
 * Represents the action where a player buys a property.
 *
 * @param tile id of the board tile where the property is located; resolved when the action is handled
 * @param size size of the property, which determines its price; must not be {@code null}
 */
public record BuyProperty(
        int tile,
        PropertySize size
) implements Action {
    /**
     * Creates an action to buy a property.
     *
     * @param tile id of the board tile where the property is located; resolved when the action is handled
     * @param size size of the property, which determines its price; must not be {@code null}
     */
    public BuyProperty {
        Objects.requireNonNull(size, "size must not be null");
    }
}
