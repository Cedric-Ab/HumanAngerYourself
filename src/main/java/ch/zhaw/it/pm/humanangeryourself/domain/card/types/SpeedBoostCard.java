package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;

/**
 * Hand card that replaces the current die roll with a new roll that is doubled.
 */
public class SpeedBoostCard implements ActionModifier.RollModifier {
    /**
     * Creates a new instance of {@link SpeedBoostCard}.
     */
    public SpeedBoostCard() { }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#SPEED_BOOST}
     */
    @Override
    public CardType type() {
        return CardType.SPEED_BOOST;
    }

    @Override
    public int factor() {
        return 2;
    }
}
