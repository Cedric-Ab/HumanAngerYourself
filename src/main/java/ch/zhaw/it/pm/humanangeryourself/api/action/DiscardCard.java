package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * Represents the action where a player discards a card from their hand.
 *
 * @param card type of the card to be discarded; must not be {@code null}
 */
public record DiscardCard(
        CardType card
) implements Action {
    /**
     * Creates an action to discard the specified card from a player's hand.
     *
     * @param card type of the card to be discarded; must not be {@code null}
     */
    public DiscardCard {
        Objects.requireNonNull(card, "card must not be null");
    }
}
