package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;

import java.util.List;
import java.util.stream.Stream;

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
         * @param currentConfig the current gambling configuration
         * @return the gambling configuration
         */
        GamblingConfig getGamblingConfig(GamblingConfig currentConfig);

        /**
         * Transforms the sampled gambling result.
         *
         * @param result the result of the spin
         * @return the result to apply
         */
        default GambleResult modifyResult(GambleResult result) {
            return result;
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
         * Returns the possible values that can be rolled with this modifier.
         *
         * @return the possible values that can be rolled with this modifier
         */
        default List<Integer> possibleValues() {
            return Stream.of(1, 2, 3, 4, 5, 6)
                    .map(i -> i * factor())
                    .toList();
        }

        /**
         * The factor by which the rolled value is multiplied.
         * <p>
         * For example, a factor of 2 turns the possible rolls 1 to 6 into 2, 4, 6, 8, 10 and 12.</p>
         *
         * @return the factor by which the rolled value is multiplied
         */
        int factor();
    }
}
