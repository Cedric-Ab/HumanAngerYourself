package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Objects;
import java.util.Optional;

/**
 * Describes what the phase driver should do after processing or handling an action.
 */
public sealed interface PhaseOutcome permits PhaseOutcome.Wait, PhaseOutcome.Transition, PhaseOutcome.Finished {
    /**
     * The current phase is waiting for a player decision.
     */
    record Wait() implements PhaseOutcome { }

    /**
     * Enter the next phase, optionally dispatching an action once it is ready.
     *
     * @param nextPhase    the next phase to enter
     * @param forcedAction an action to dispatch on behalf of a player after entering the next phase
     */
    record Transition(GamePhase nextPhase, Optional<ForcedAction> forcedAction) implements PhaseOutcome {
        /**
         * Creates a transition to the next phase with an optional forced action to dispatch on behalf of a player.
         */
        public Transition {
            Objects.requireNonNull(nextPhase, "nextPhase");
            Objects.requireNonNull(forcedAction, "forcedAction");
        }

        /**
         * Creates a transition to the next phase without any forced action.
         *
         * @param nextPhase the next phase to enter
         */
        public Transition(GamePhase nextPhase) {
            this(nextPhase, Optional.empty());
        }

        /**
         * Creates a transition to the next phase with a forced action to dispatch on behalf of a player.
         *
         * @param nextPhase the next phase to enter
         * @param player    the player on whose behalf the action is dispatched
         * @param action    the action to dispatch
         */
        public Transition(GamePhase nextPhase, Player player, Action action) {
            this(nextPhase, Optional.of(new ForcedAction(player, action)));
        }
    }

    /**
     * An action to dispatch on behalf of a player after entering a phase.
     *
     * @param player the player on whose behalf the action is dispatched, must not be {@code null}
     * @param action the action to dispatch, must not be {@code null}
     */
    record ForcedAction(Player player, Action action) {
        /**
         * Creates a forced action to dispatch on behalf of a player.
         */
        public ForcedAction {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(action, "action");
        }
    }

    /**
     * The game has finished and no further phase processing is needed.
     */
    record Finished() implements PhaseOutcome { }
}
