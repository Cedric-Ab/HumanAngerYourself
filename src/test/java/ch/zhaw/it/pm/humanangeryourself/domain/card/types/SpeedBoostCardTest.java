package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;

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
     * Every number of the die is doubled.
     */
    @Test
    void doublesEveryNumberOfTheDie() {
        assertEquals(2, card.factor());
    }

    /**
     * The card knows its type.
     */
    @Test
    void hasSpeedBoostType() {
        assertEquals(CardType.SPEED_BOOST, card.type());
    }
}
