package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;

import java.util.Objects;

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

    /**
     * Forces the spin to award a card while preserving the configured amount range.
     *
     * @param currentConfig the current gambling configuration; must not be {@code null}
     * @return a non-null configuration that always produces a card
     */
    @Override
    public GamblingConfig getGamblingConfig(GamblingConfig currentConfig) {
        Objects.requireNonNull(currentConfig, "currentConfig must not be null");
        return new GamblingConfig(0, 0, 1,
                currentConfig.amountUpperBound(), currentConfig.amountLowerBound());
    }
}
