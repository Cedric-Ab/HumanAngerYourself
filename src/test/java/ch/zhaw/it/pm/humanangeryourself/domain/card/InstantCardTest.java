package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.config.CardConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.CharityCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.JackpotCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the instant cards {@link JackpotCard} and {@link CharityCard}.
 */
class InstantCardTest extends CardTestBase {

    @BeforeEach
    void setUp() {
        useCardConfig(new CardConfig(500, -300));
    }

    /**
     * The jackpot pays the configured amount, whatever the player owned before.
     */
    @ParameterizedTest
    @ValueSource(longs = {-200, 0, 1_000})
    void jackpotPaysConfiguredAmount(long money) {
        setMoney(red, money);

        new JackpotCard().apply(game, red);

        assertEquals(money + 500, red.getMoney());
    }

    /**
     * Charity takes the configured amount, even from players without money.
     */
    @ParameterizedTest
    @ValueSource(longs = {-200, 0, 1_000})
    void charityTakesConfiguredAmount(long money) {
        setMoney(red, money);

        new CharityCard().apply(game, red);

        assertEquals(money - 300, red.getMoney());
    }

    /**
     * Only the player who drew the card is affected.
     */
    @Test
    void othersAreNotAffected() {
        setMoney(yellow, 1_000);

        new JackpotCard().apply(game, red);
        assertEquals(1_000, yellow.getMoney());

        new CharityCard().apply(game, red);
        assertEquals(1_000, yellow.getMoney());
    }

    /**
     * Instant cards affect only their own player, so nobody can defend against them.
     */
    @Test
    void haveNoDefender() {
        assertTrue(new JackpotCard().getDefender(game, red).isEmpty());
        assertTrue(new CharityCard().getDefender(game, red).isEmpty());
    }
}
