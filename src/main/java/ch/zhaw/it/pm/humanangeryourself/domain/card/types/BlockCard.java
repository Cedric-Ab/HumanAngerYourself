package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Block;

/**
 * Hand card that blocks another card.
 */
public class BlockCard implements Block {

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#BLOCK}
     */
    @Override
    public CardType type() {
        return CardType.BLOCK;
    }
}
