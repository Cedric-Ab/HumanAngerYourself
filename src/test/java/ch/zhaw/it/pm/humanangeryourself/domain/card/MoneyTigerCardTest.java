package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.CardResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.MoneyResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.MoneyTigerCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link MoneyTigerCard}.
 */
class MoneyTigerCardTest {

    private final MoneyTigerCard card = new MoneyTigerCard();

    /**
     * The card forces the player to gamble.
     */
    @Test
    void forcesGamble() {
        assertInstanceOf(Gamble.class, card.forcedAction());
    }

    /**
     * The modified spin is always a win, and the amount limits stay the same.
     */
    @Test
    void spinAlwaysWins() {
        GamblingConfig current = new GamblingConfig(48, 32, 20, 500L, 10L);

        assertEquals(new GamblingConfig(1, 0, 0, 500L, 10L), card.getGamblingConfig(current));
    }

    /**
     * The payout is doubled.
     */
    @ParameterizedTest
    @ValueSource(longs = {10, 400, 99_999})
    void doublesWin(long amount) {
        assertEquals(new MoneyResult(2 * amount), card.modifyResult(new MoneyResult(amount)));
    }

    /**
     * Results other than money are kept as they are.
     */
    @Test
    void keepsCardResult() {
        GambleResult result = new CardResult(CardType.JACKPOT);

        assertSame(result, card.modifyResult(result));
    }

    /**
     * The card knows its type.
     */
    @Test
    void hasMoneyTigerType() {
        assertEquals(CardType.MONEY_TIGER, card.type());
    }
}
