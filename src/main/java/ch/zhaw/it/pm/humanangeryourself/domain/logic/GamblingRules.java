package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.GambleModifier;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Defines the rules for the gambling mechanic.
 * <p>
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
     * @param config the custom configuration to use; must not be {@code null}
     */
    public GamblingRules(GamblingConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    /**
     * Simulates a gambling round and determines the outcome.
     * <p>
     * The outcome is chosen according to the configured weights.
     *
     * @return a {@link GambleResult} containing a random card if the player receives a card,
     *         a negative amount if the player loses, or a positive amount if the player wins.
     *         Win amounts lie in [lower bound, upper bound), loss amounts in (-upper bound, -lower bound]
     */
    public GambleResult spin() {
        return spinWithConfig(config);
    }

    /**
     * Simulates a gambling round using the configuration supplied by a modifier.
     *
     * @param modifier the modifier applied to the base configuration; must not be {@code null}
     * @return the result of the modified spin
     */
    public GambleResult spin(GambleModifier modifier) {
        Objects.requireNonNull(modifier, "modifier must not be null");
        return modifier.modifyResult(spinWithConfig(modifier.getGamblingConfig(config)));
    }

    private GambleResult spinWithConfig(GamblingConfig customConfig) {
        long totalWeight = (long) customConfig.cardWeight() + customConfig.lossWeight() + customConfig.winWeight();
        long chance = RANDOM.nextLong(totalWeight);

        if (chance < customConfig.cardWeight()) {
            return spinCard();
        } else if (chance < (long) customConfig.lossWeight() + customConfig.cardWeight()) {
            long amount = -RANDOM.nextLong(customConfig.amountLowerBound(), customConfig.amountUpperBound());
            return new GambleResult.MoneyResult(amount);
        } else {
            return customConfig == this.config ? spinWin() : spinWin(customConfig);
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

    private GambleResult.MoneyResult spinWin() {
        return spinWin(config);
    }

    private GambleResult.MoneyResult spinWin(GamblingConfig customConfig) {
        long amount = RANDOM.nextLong(customConfig.amountLowerBound(), customConfig.amountUpperBound());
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
