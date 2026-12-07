package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * Represents the action where a player buys a card from an NPC.
 * <p>
 * The price is not part of the action, it depends on the NPC. The UI finds it with
 * {@code snapshot.npcAt(tile).flatMap(npc -> npc.offerFor(card))}.
 *
 * @param tile id of the tile where the selling NPC stands; resolved when the action is handled
 * @param card type of the card to be bought; must not be {@code null}
 */
public record BuyCard(
        int tile,
        CardType card
) implements Action {
    /**
     * Creates an action to buy a card from an NPC.
     *
     * @param tile id of the tile where the selling NPC stands; resolved when the action is handled
     * @param card type of the card to be bought; must not be {@code null}
     */
    public BuyCard {
        Objects.requireNonNull(card, "card must not be null");
    }
}
