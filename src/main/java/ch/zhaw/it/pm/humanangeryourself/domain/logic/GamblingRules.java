package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.GambleModifier;

import java.util.List;
import java.util.Random;

/**
 * Defines the rules for the gambling mechanic.
 * A spin has one of three outcomes: the player receives a random card, loses a random amount
 * of money, or wins a random amount of money. The probabilities are proportional to the
 * outcome weights in the {@link GamblingConfig}. Win and loss amounts are drawn from the range
 * defined by the configuration's lower and upper bounds.
 */
public class GamblingRules {

    /** Source of randomness shared by all instances. */
    private static final Random RANDOM = new Random();

    /** The configuration defining the outcome weights and the amount bounds. */
    private final GamblingConfig config;

    /**
     * Creates a new instance of the gambling rules with the default configuration.
     */
    public GamblingRules() {
        this(GamblingConfig.defaults());
    }

    /**
     * Creates a new instance of the gambling rules with a custom configuration.
     *
     * @param config the custom configuration to use
     */
    public GamblingRules(GamblingConfig config) { this.config = config; }

    /**
     * Simulates a gambling round and determines the outcome.
     * The outcome is chosen according to the configured weights.
     *
     * @return a {@link GambleResult} containing a random card if the player receives a card,
     *         a negative amount if the player loses, or a positive amount if the player wins.
     *         Amounts lie between the configured lower bound (inclusive) and upper bound
     *         (exclusive), negated in the case of a loss
     */
    public GambleResult spin() {
        return spinWithConfig(config);
    }

    /**
     * Simulates a gambling round using the configuration supplied by a modifier.
     *
     * @param modifier the modifier applied to the base configuration
     * @return the result of the modified spin
     */
    public GambleResult spin(GambleModifier modifier) {
        return modifier.modifyResult(spinWithConfig(modifier.getGamblingConfig(config)));
    }

    private GambleResult spinWithConfig(GamblingConfig config) {
        long totalWeight = (long) config.cardWeight() + config.lossWeight() + config.winWeight();
        long chance = RANDOM.nextLong(totalWeight);

        if (chance < config.cardWeight()) {
            return spinCard();
        } else if (chance < (long) config.lossWeight() + config.cardWeight()) {
            long amount = -RANDOM.nextLong(config.amountLowerBound(), config.amountUpperBound());
            return new GambleResult.MoneyResult(amount);
        } else {
            return config == this.config ? spinWin() : spinWin(config);
        }
    }

    /**
     * Produces a card outcome without regard to the configured weights.
     *
     * @return a {@link GambleResult.CardResult} containing a randomly chosen card
     * @see #receiveCard()
     */
    private GambleResult.CardResult spinCard() {
        return new GambleResult.CardResult(receiveCard());
    }

    /**
     * Produces a winning outcome without regard to the configured weights.
     *
     * @return a {@link GambleResult.MoneyResult} containing a positive amount between the configured lower
     *         bound (inclusive) and upper bound (exclusive)
     */
    private GambleResult.MoneyResult spinWin() {
        return spinWin(config);
    }

    private GambleResult.MoneyResult spinWin(GamblingConfig config) {
        long amount = RANDOM.nextLong(config.amountLowerBound(), config.amountUpperBound());
        return new GambleResult.MoneyResult(amount);
    }

    /**
     * Picks a random card type, each type being equally likely.
     *
     * @return a randomly chosen {@link CardType} out of {@link CardType#all()}
     */
    private CardType receiveCard() {
        List<CardType> cards = CardType.all();
        return cards.get(RANDOM.nextInt(cards.size()));
    }
}
