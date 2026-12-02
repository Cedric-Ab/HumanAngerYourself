package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.SpeedBoostCard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Tests for {@link SpeedBoostCard}.
 */
class SpeedBoostCardTest {

    private final SpeedBoostCard card = new SpeedBoostCard();

    /**
     * The card forces the player to roll.
     */
    @Test
    void forcesRoll() {
        assertInstanceOf(Roll.class, card.forcedAction());
    }

    /**
     * Every number of the die is doubled, so only even numbers from 2 to 12 can come up.
     */
    @Test
    void doublesEveryNumberOfTheDie() {
        assertEquals(2, card.factor());
        assertEquals(List.of(2, 4, 6, 8, 10, 12), card.possibleValues());
    }

    /**
     * The card knows its type.
     */
    @Test
    void hasSpeedBoostType() {
        assertEquals(CardType.SPEED_BOOST, card.type());
    }
}
