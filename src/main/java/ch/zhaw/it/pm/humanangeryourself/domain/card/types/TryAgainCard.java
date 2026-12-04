package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;

/**
 * Hand card that performs a gambling spin for a new card instead of money.
 */
public class TryAgainCard implements ActionModifier.GambleModifier {
    /**
     * Creates a new instance of {@link TryAgainCard}.
     */
    public TryAgainCard() { }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#TRY_AGAIN}
     */
    @Override
    public CardType type() {
        return CardType.TRY_AGAIN;
    }

    @Override
    public GamblingConfig getGamblingConfig(GamblingConfig currentConfig) {
        return new GamblingConfig(0, 0, 1,
                currentConfig.amountUpperBound(), currentConfig.amountLowerBound());
    }
}
