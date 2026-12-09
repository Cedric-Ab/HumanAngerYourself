package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;

import java.util.Objects;

/**
 * Hand card that performs a gambling spin and pays out double the winnings.
 */
public class MoneyTigerCard implements ActionModifier.GambleModifier {
    /**
     * Creates a new instance of the MoneyTigerCard.
     */
    public MoneyTigerCard() { }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#MONEY_TIGER}
     */
    @Override
    public CardType type() {
        return CardType.MONEY_TIGER;
    }

    /**
     * Forces the spin to award money while preserving its configured amount range.
     *
     * @param currentConfig the current gambling configuration; must not be {@code null}
     * @return a non-null configuration that always produces a money win
     */
    @Override
    public GamblingConfig getGamblingConfig(GamblingConfig currentConfig) {
        Objects.requireNonNull(currentConfig, "currentConfig must not be null");
        return new GamblingConfig(1, 0, 0,
                currentConfig.amountUpperBound(), currentConfig.amountLowerBound());
    }

    /**
     * Doubles a money result and leaves card results unchanged.
     *
     * @param result the result of the spin; must not be {@code null}
     * @return the modified non-null result
     * @throws ArithmeticException if doubling a money result overflows
     */
    @Override
    public GambleResult modifyResult(GambleResult result) {
        Objects.requireNonNull(result, "result must not be null");
        if (result instanceof GambleResult.MoneyResult(long amount)) {
            return new GambleResult.MoneyResult(Math.multiplyExact(amount, 2));
        }
        return result;
    }
}
