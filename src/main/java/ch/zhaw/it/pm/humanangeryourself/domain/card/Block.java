package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Optional;

/**
 * Represents a block card, a special kind of {@link Card} that can be played
 * in reaction to a {@link CardType#isBlockable()} card.
 *
 * <p>A block card does not take effect on its own. Instead, it is applied to
 * another card. The result of this interaction is returned to the caller, which allows block
 * cards to be chained or evaluated by the game logic.</p>
 *
 * @see Card
 */
public interface Block extends Card {
    /**
     * Applies this block to the given card.
     *
     * <p>The returned value represents the outcome of the interaction between
     * this block and the given card. A block negates its effect.</p>
     *
     * @param card the card this block is applied to; must not be {@code null}
     * @return an {@link Optional} containing the card that remains in effect
     *         after the block has been applied, or {@link Optional#empty()}
     *         if the card was completely blocked
     * @throws NullPointerException if {@code card} is {@code null}
     */
    Optional<ApplicableCard> apply(ApplicableCard card);
}
