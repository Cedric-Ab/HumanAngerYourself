package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * Represents the action where a player activates one of the cards in their hand.
 *
 * @param card type of the card to be activated; must not be {@code null}
 */
public record PlayCard(
        CardType card
) implements Action {
    /**
     * Creates an action to activate a card from a player's hand.
     *
     * @param card type of the card to be activated; must not be {@code null}
     */
    public PlayCard {
        Objects.requireNonNull(card, "card must not be null");
    }
}
