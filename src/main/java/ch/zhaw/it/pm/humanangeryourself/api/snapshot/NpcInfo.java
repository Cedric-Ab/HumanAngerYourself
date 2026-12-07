package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Information about an NPC.
 * <p>
 * Contains all offers of the NPC, also those the viewer cannot buy right now.
 * Which cards can be bought right now is given by the
 * {@link ch.zhaw.it.pm.humanangeryourself.api.action.BuyCard} actions in the {@link DecisionInfo}.
 * </p>
 *
 * @param tile   where the NPC is located
 * @param name   name of the NPC; must not be {@code null}
 * @param offers cards and their prices offered by this NPC; must not be {@code null}; must not contain
 *               {@code null} elements
 */
public record NpcInfo(
        int tile,
        String name,
        List<CardOffer> offers
) {
    /**
     * Creates information about an NPC.
     *
     * @param tile   where the NPC is located
     * @param name   name of the NPC; must not be {@code null}
     * @param offers cards and their prices offered by this NPC; must not be {@code null}; must not contain
     *               {@code null} elements
     */
    public NpcInfo {
        Objects.requireNonNull(name, "name must not be null");
        offers = List.copyOf(offers);
    }

    /**
     * Returns the offer of this NPC for the given card type.
     *
     * @param cardType type of the card to look for; must not be {@code null}
     * @return the offer with its price or an empty {@link Optional} if this NPC does not sell the card
     */
    public Optional<CardOffer> offerFor(CardType cardType) {
        Objects.requireNonNull(cardType, "cardType must not be null");
        return offers.stream()
                .filter(offer -> offer.cardType() == cardType)
                .findFirst();
    }
}
