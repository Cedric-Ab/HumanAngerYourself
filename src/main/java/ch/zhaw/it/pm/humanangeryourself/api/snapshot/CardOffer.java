package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * One of the offers made by an NPC.
 *
 * @param cardType type of the offered card; must not be {@code null}
 * @param price    price of the offered card
 */
public record CardOffer(
        CardType cardType,
        long price
) {
    /**
     * Validates the values.
     *
     * @param cardType type of the offered card; must not be {@code null}
     * @param price    price of the offered card
     * @throws NullPointerException     if cardType is {@code null}
     * @throws IllegalArgumentException if price is negative
     */
    public CardOffer {
        Objects.requireNonNull(cardType, "cardType must not be null");
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
    }
}
