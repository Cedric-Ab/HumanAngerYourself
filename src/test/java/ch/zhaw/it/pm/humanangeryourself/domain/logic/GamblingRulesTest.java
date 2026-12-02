package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.CardResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.MoneyResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.GambleModifier;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link GamblingRules}.
 */
class GamblingRulesTest {

    /**
     * Won or lost amounts always stay within the configured limits.
     */
    @Test
    void amountStaysWithinLimits() {
        GamblingRules rules = new GamblingRules(new GamblingConfig(50, 50, 0, 500L, 10L));

        for (int i = 0; i < 1000; i++) {
            MoneyResult result = assertInstanceOf(MoneyResult.class, rules.spin());
            long amount = Math.abs(result.amount());
            assertTrue(amount >= 10 && amount < 500, "amount out of range: " + amount);
        }
    }

    /**
     * Over many spins, players win money, lose money and draw cards.
     */
    @Test
    void canWinLoseAndDrawCards() {
        GamblingRules rules = new GamblingRules();
        boolean won = false;
        boolean lost = false;
        boolean drewCard = false;

        for (int i = 0; i < 1000; i++) {
            GambleResult result = rules.spin();
            won |= result instanceof MoneyResult money && money.amount() > 0;
            lost |= result instanceof MoneyResult money && money.amount() < 0;
            drewCard |= result instanceof CardResult;
        }

        assertTrue(won && lost && drewCard);
    }

    /**
     * With only the win weight set, every spin pays out within the limits.
     */
    @Test
    void onlyWinWeightAlwaysPays() {
        GamblingRules rules = new GamblingRules(new GamblingConfig(1, 0, 0, 500L, 10L));

        for (int i = 0; i < 1000; i++) {
            long amount = assertInstanceOf(MoneyResult.class, rules.spin()).amount();
            assertTrue(amount >= 10 && amount < 500, "amount out of range: " + amount);
        }
    }

    /**
     * With only the loss weight set, every spin costs money within the limits.
     */
    @Test
    void onlyLossWeightAlwaysCosts() {
        GamblingRules rules = new GamblingRules(new GamblingConfig(0, 1, 0, 500L, 10L));

        for (int i = 0; i < 1000; i++) {
            long amount = assertInstanceOf(MoneyResult.class, rules.spin()).amount();
            assertTrue(amount <= -10 && amount > -500, "amount out of range: " + amount);
        }
    }

    /**
     * Every type of card can be drawn.
     */
    @Test
    void everyCardCanBeDrawn() {
        GamblingRules rules = new GamblingRules(new GamblingConfig(0, 0, 1, 500L, 10L));

        Set<CardType> drawn = Stream.generate(() -> assertInstanceOf(CardResult.class, rules.spin()).cardType())
                .limit(1000)
                .collect(Collectors.toSet());

        assertEquals(Set.copyOf(CardType.all()), drawn);
    }

    /**
     * A modifier replaces the configuration of the spin and can change its result.
     */
    @Test
    void modifierChangesConfigAndResult() {
        GamblingRules rules = new GamblingRules(new GamblingConfig(0, 1, 0, 500L, 10L));
        GambleModifier onlyWinsTimesTen = new GambleModifier() {
            @Override
            public GamblingConfig getGamblingConfig(GamblingConfig currentConfig) {
                return new GamblingConfig(1, 0, 0, currentConfig.amountUpperBound(), currentConfig.amountLowerBound());
            }

            @Override
            public GambleResult modifyResult(GambleResult result) {
                return new MoneyResult(((MoneyResult) result).amount() * 10);
            }

            @Override
            public CardType type() {
                return CardType.MONEY_TIGER;
            }
        };

        for (int i = 0; i < 1000; i++) {
            long amount = assertInstanceOf(MoneyResult.class, rules.spin(onlyWinsTimesTen)).amount();
            assertTrue(amount >= 100 && amount < 5_000 && amount % 10 == 0, "unexpected amount: " + amount);
        }
    }
}
