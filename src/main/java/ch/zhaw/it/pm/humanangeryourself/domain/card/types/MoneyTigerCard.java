package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;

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

    @Override
    public GamblingConfig getGamblingConfig(GamblingConfig currentConfig) {
        return new GamblingConfig(1, 0, 0,
                currentConfig.amountUpperBound(), currentConfig.amountLowerBound());
    }

    @Override
    public GambleResult modifyResult(GambleResult result) {
        if (result instanceof GambleResult.MoneyResult(long amount)) {
            return new GambleResult.MoneyResult(Math.multiplyExact(amount, 2));
        }
        return result;
    }
}
