package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

/**
 * Represents a block card, a special kind of {@link Card} that can be played
 * in reaction to another card whose {@link CardType#isBlockable()} returns {@code true}.
 *
 * <p>A block card does not take effect on its own. Instead, it is applied to
 * another card.</p>
 *
 * @see Card
 */
public non-sealed interface Block extends Card {

}
