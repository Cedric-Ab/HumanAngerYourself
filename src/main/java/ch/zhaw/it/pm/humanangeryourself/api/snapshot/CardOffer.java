package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * Represents one of the offers made by an NPC.
 *
 * @param cardType type of the offered card; must not be {@code null}
 * @param price    price of the offered card; must be non-negative
 */
public record CardOffer(
        CardType cardType,
        long price
) {
    /**
     * Validates the values.
     *
     * @param cardType type of the offered card; must not be {@code null}
     * @param price    price of the offered card; must be non-negative
     */
    public CardOffer {
        Objects.requireNonNull(cardType, "cardType must not be null");
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
    }
}
