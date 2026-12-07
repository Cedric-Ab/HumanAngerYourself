package ch.zhaw.it.pm.humanangeryourself.domain.model;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.CardOffer;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A non-player character on the board that sells action cards.
 *
 * @param name   name of the NPC; must not be {@code null}
 * @param offers unmodifiable list of cards this NPC sells and their prices; must not be {@code null} or contain
 *               {@code null} elements, must contain at least one offer, and must not contain instant cards or
 *               duplicate card types
 */
public record Npc(String name, List<CardOffer> offers) {
    /**
     * Creates a new NPC with the given offers.
     *
     * @param name   name of the NPC; must not be {@code null}
     * @param offers cards this NPC sells and their prices; must not be {@code null} or contain {@code null} elements,
     *               must contain at least one offer, and must not contain instant cards or duplicate card types
     * @throws IllegalArgumentException if {@code offers} is empty, contains an instant card, or contains duplicate
     *                                  card types
     */
    public Npc(String name, List<CardOffer> offers) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.offers = List.copyOf(Objects.requireNonNull(offers, "offers must not be null"));
        if (this.offers.isEmpty()) {
            throw new IllegalArgumentException("NPC must offer at least one card");
        }
        if (this.offers.stream().anyMatch(offer -> offer.cardType().isInstant())) {
            throw new IllegalArgumentException("NPCs may only sell hand cards");
        }
        if (this.offers.stream().map(CardOffer::cardType).distinct().count() != this.offers.size()) {
            throw new IllegalArgumentException("NPC offers a card type more than once");
        }
    }

    /**
     * Returns the offer of this NPC for the given card type.
     *
     * @param cardType type of the card to look for; must not be {@code null}
     * @return the offer, or an empty Optional if this NPC does not sell the card
     */
    public Optional<CardOffer> findOffer(CardType cardType) {
        Objects.requireNonNull(cardType, "cardType must not be null");
        return offers().stream()
                .filter(offer -> offer.cardType() == cardType)
                .findFirst();
    }
}
