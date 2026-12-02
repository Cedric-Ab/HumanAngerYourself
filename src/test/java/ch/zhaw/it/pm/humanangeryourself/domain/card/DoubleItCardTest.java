package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.domain.card.types.DoubleItCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link DoubleItCard}.
 */
class DoubleItCardTest extends CardTestBase {

    private final DoubleItCard card = new DoubleItCard();

    @BeforeEach
    void setUp() {
        setMoney(red, 1_000);
        setMoney(yellow, 1_000);
        setMoney(blue, 1_000);
    }

    /**
     * The next player gets twice the debt, the player is debt free and nobody else is affected.
     */
    @Test
    void passesDoubledDebtToNextPlayer() {
        setMoney(red, -200);

        card.apply(game, red);

        assertEquals(0, red.getMoney());
        assertEquals(600, yellow.getMoney());
        assertEquals(1_000, blue.getMoney());
    }

    /**
     * After the last player comes the first one again.
     */
    @Test
    void lastPlayerPassesToFirst() {
        setMoney(blue, -200);

        card.apply(game, blue);

        assertEquals(0, blue.getMoney());
        assertEquals(600, red.getMoney());
        assertEquals(1_000, yellow.getMoney());
    }

    /**
     * Debt is added to the debt the next player already has.
     */
    @Test
    void addsToExistingDebt() {
        setMoney(red, -200);
        setMoney(yellow, -100);

        card.apply(game, red);

        assertEquals(-500, yellow.getMoney());
    }

    /**
     * The next player is the one who can defend against the card.
     */
    @Test
    void nextPlayerIsDefender() {
        assertEquals(Optional.of(yellow), card.getDefender(game, red));
        assertEquals(Optional.of(red), card.getDefender(game, blue));
    }

    /**
     * The card can only be played while the player is in debt.
     */
    @ParameterizedTest
    @CsvSource({
            "-1, true",
            "0,  false",
            "1,  false"
    })
    void applicableOnlyInDebt(long money, boolean applicable) {
        setMoney(red, money);

        assertEquals(applicable, card.isApplicable(game, red));
    }

    /**
     * A player without debt is rejected, and nobody's money changes.
     */
    @Test
    void rejectsPlayerWithoutDebt() {
        setMoney(red, 1);

        assertThrows(IllegalStateException.class, () -> card.assertApplicable(game, red));
        assertEquals(1, red.getMoney());
        assertEquals(1_000, yellow.getMoney());
    }
}
