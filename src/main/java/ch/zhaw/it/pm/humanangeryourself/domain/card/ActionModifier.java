package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;

import java.util.Objects;

/**
 * A card that forces the player's next action and modifies how it is carried out,
 * for example by changing the gambling odds or the values of a roll.
 */
public sealed interface ActionModifier extends Card {
    @Override
    CardType type();

    /**
     * Returns the action that is forced to be executed next by this modifier.
     *
     * @return the action that is forced by this modifier
     */
    Action forcedAction();

    /**
     * Represents a modifier that can be applied to an action in the game that involves gambling.
     */
    non-sealed interface GambleModifier extends ActionModifier {
        @Override
        default Action forcedAction() {
            return new Gamble();
        }

        /**
         * Returns the gambling configuration for this modifier.
         *
         * @param currentConfig the current gambling configuration; must not be {@code null}
         * @return the non-null gambling configuration for this modifier
         */
        GamblingConfig getGamblingConfig(GamblingConfig currentConfig);

        /**
         * Transforms the sampled gambling result.
         *
         * @param result the result of the spin; must not be {@code null}
         * @return the non-null result to apply
         */
        default GambleResult modifyResult(GambleResult result) {
            return Objects.requireNonNull(result, "result must not be null");
        }
    }

    /**
     * Represents a modifier that can be applied to an action in the game that involves rolling a die.
     */
    non-sealed interface RollModifier extends ActionModifier {
        @Override
        default Action forcedAction() {
            return new Roll();
        }

        /**
         * Returns the positive factor by which the rolled value is multiplied.
         * <p>
         * For example, a factor of 2 turns the possible rolls 1 to 6 into 2, 4, 6, 8, 10 and 12.</p>
         *
         * @return the factor by which the rolled value is multiplied; must be positive
         */
        int factor();
    }
}
