package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.CardResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.TryAgainCard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link TryAgainCard}.
 */
class TryAgainCardTest {

    private final TryAgainCard card = new TryAgainCard();

    /**
     * The card forces the player to gamble.
     */
    @Test
    void forcesGamble() {
        assertInstanceOf(Gamble.class, card.forcedAction());
    }

    /**
     * The modified spin always gives a card, and the amount limits stay the same.
     */
    @Test
    void spinAlwaysGivesCard() {
        GamblingConfig current = new GamblingConfig(48, 32, 20, 500L, 10L);

        assertEquals(new GamblingConfig(0, 0, 1, 500L, 10L), card.getGamblingConfig(current));
    }

    /**
     * The drawn card is kept as it is.
     */
    @Test
    void keepsDrawnCard() {
        GambleResult result = new CardResult(CardType.SWITCH);

        assertSame(result, card.modifyResult(result));
    }

    /**
     * The card knows its type.
     */
    @Test
    void hasTryAgainType() {
        assertEquals(CardType.TRY_AGAIN, card.type());
    }
}
