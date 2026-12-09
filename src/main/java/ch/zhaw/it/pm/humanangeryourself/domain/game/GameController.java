package ch.zhaw.it.pm.humanangeryourself.domain.game;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.DecisionInfo;
import ch.zhaw.it.pm.humanangeryourself.domain.game.phase.GamePhase;
import ch.zhaw.it.pm.humanangeryourself.domain.game.phase.PhaseOutcome;
import ch.zhaw.it.pm.humanangeryourself.domain.game.phase.StartOfTurnPhase;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Coordinates game phases, submits player actions to the active phase, and notifies observers after state changes.
 * <p>
 * It provides methods for submitting actions, retrieving decisions, and accessing the game instance.
 */
public class GameController {
    private final List<GameObserver> observers = new ArrayList<>();

    private final Game game;

    private GamePhase currentPhase;
    private boolean finished;

    /**
     * Creates a new instance of the GameController with the specified game instance.
     *
     * @param game the game instance to be controlled by this controller; must not be {@code null}
     */
    public GameController(Game game) {
        this.game = Objects.requireNonNull(game, "game must not be null");
        startGame();
    }

    /**
     * Registers an observer that is notified after every state change.
     *
     * @param observer the observer to register; must not be {@code null}
     */
    public void addObserver(GameObserver observer) {
        observers.add(Objects.requireNonNull(observer, "observer"));
    }

    /**
     * Notifies all registered observers that the game state has changed.
     * <p>
     * Called once per submitted action, after all phase transitions have been processed.
     */
    private void notifyObservers() {
        for (GameObserver observer : List.copyOf(observers)) {
            observer.onGameChanged();
        }
    }

    /**
     * Submits an action for the specified player.
     *
     * @param color  the color of the player submitting the action; must not be {@code null}
     * @param action the action being submitted; must not be {@code null}
     * @throws InvalidActionException   if the action is invalid for the current game state or player
     * @throws IllegalArgumentException if no player with the specified color exists in the game
     */
    public void submit(PlayerColor color, Action action) {
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(action, "action");
        Player player = game.getPlayer(color);
        if (finished) {
            throw new InvalidActionException(player, action, "Game is over, no further actions are allowed.");
        }
        advance(currentPhase.handle(player, action));
        notifyObservers();
    }

    /**
     * Returns the current decision information for the game.
     *
     * @return the current decision information
     */
    public DecisionInfo getDecision() {
        return currentPhase.getDecision();
    }

    /**
     * Returns the game instance that is controlled by this controller.
     *
     * @return the game instance
     */
    public Game getGame() {
        return game;
    }

    private void startGame() {
        currentPhase = new StartOfTurnPhase(game);
        advance(currentPhase.process());
    }

    /**
     * Follows phase outcomes until a decision is required or the game finishes.
     *
     * @param outcome the outcome to process
     * @throws IllegalStateException if a phase transition is attempted before a forced action is applied
     */
    private void advance(PhaseOutcome outcome) {
        while (true) {
            Objects.requireNonNull(outcome, "phase outcome");
            if (outcome instanceof PhaseOutcome.Wait) {
                return;
            }
            if (outcome instanceof PhaseOutcome.Finished) {
                finished = true;
                return;
            }

            PhaseOutcome.Transition transition = (PhaseOutcome.Transition) outcome;
            currentPhase = transition.nextPhase();
            outcome = Objects.requireNonNull(currentPhase.process(), "phase outcome");
            if (transition.forcedAction().isPresent()) {
                if (!(outcome instanceof PhaseOutcome.Wait)) {
                    throw new IllegalStateException(
                            "Next phase should not be skipped before forced action is applied.");
                }
                PhaseOutcome.ForcedAction forcedAction = transition.forcedAction().get();
                outcome = currentPhase.handle(forcedAction.player(), forcedAction.action());
            }
        }
    }
}
