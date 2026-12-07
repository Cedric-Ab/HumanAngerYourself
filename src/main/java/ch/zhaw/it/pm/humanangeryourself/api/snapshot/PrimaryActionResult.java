package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;

import java.util.Objects;

/**
 * Represents the result of a primary action.
 */
public sealed interface PrimaryActionResult {
    /**
     * Represents the result of gambling.
     */
    sealed interface GambleResult extends PrimaryActionResult {
        /**
         * Represents an outcome where gambling yielded money.
         *
         * @param amount the amount of money (may be negative)
         */
        record MoneyResult(long amount) implements GambleResult { }

        /**
         * Represents an outcome where gambling yielded a card.
         *
         * @param cardType the card type (may not be null)
         */
        record CardResult(CardType cardType) implements GambleResult {
            /**
             * Creates a new CardResult with the given card type.
             *
             * @param cardType the card type (may not be null)
             */
            public CardResult {
                Objects.requireNonNull(cardType, "Card type may not be null");
            }
        }
    }

    /**
     * Represents the result of a die roll.
     *
     * @param dieRoll       the die roll, must be greater than 0 and smaller than or equal to 6
     * @param effectiveRoll the effective roll, must be greater or equal to 0
     */
    record RollResult(int dieRoll, int effectiveRoll) implements PrimaryActionResult {
        /**
         * Creates a new RollResult with the given die roll and effective roll.
         *
         * @throws IllegalArgumentException if the die roll is less than 1 or if the effective roll is less than 0
         */
        public RollResult {
            if (dieRoll < 1) {
                throw new IllegalArgumentException("Die roll must be greater than 0, but was " + dieRoll);
            }
            if (effectiveRoll < 0) {
                throw new IllegalArgumentException(
                        "Effective roll must be greater or equal than 0, but was " + effectiveRoll);
            }
            if (dieRoll > 6) {
                System.err.println("Warning: Die roll is greater than 6, which is unusual. Die roll: " + dieRoll);
            }
        }

        /**
         * Creates a new RollResult with the given die roll and effective roll equal to the die roll.
         *
         * @param dieRoll the die roll, must be greater than 0
         */
        public RollResult(int dieRoll) {
            this(dieRoll, dieRoll);
        }

        /**
         * Creates a new RollResult with the given die roll and effective roll.
         *
         * @param newEffectiveRoll the effective roll, must be greater or equal to 0
         * @return a new RollResult with the same die roll and the given effective roll
         */
        public RollResult withEffectiveRoll(int newEffectiveRoll) {
            return new RollResult(dieRoll, newEffectiveRoll);
        }

        /**
         * Applies a factor to the effective roll
         * and returns a new RollResult with the same die roll and the modified effective roll.
         *
         * @param factor the factor to apply to the effective roll
         * @return a new RollResult with the same die roll and the modified effective roll
         * @throws IllegalArgumentException if the factor is less than or equal to 0
         * @see #withEffectiveRoll(int)
         */
        public RollResult applyFactor(int factor) {
            if (factor <= 0) throw new IllegalArgumentException("Factor must be greater than 0, but was " + factor);
            return this.withEffectiveRoll(this.effectiveRoll * factor);
        }
    }
}
