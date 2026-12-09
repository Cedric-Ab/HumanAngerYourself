package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;
import java.util.Objects;

/**
 * Represents the game phase when the game is over.
 * <p>
 * This phase is reached when a player has won the game.
 */
public class GameOverPhase extends GamePhaseBase {
    private final Player winner;

    /**
     * Creates a new instance of the GameOverPhase.
     *
     * @param game   the game instance this phase belongs to; must not be {@code null}
     * @param winner the player who has won the game; must not be {@code null}
     */
    public GameOverPhase(Game game, Player winner) {
        super(game);
        this.winner = Objects.requireNonNull(winner, "winner must not be null");
    }

    /**
     * Marks the winner and finishes the game.
     *
     * @return a finished outcome
     */
    @Override
    public PhaseOutcome process() {
        getGame().setAsWinner(winner);

        setDecisionInfo(winner, List.of());
        return new PhaseOutcome.Finished();
    }

    /**
     * Rejects all actions because the game has finished.
     *
     * @param player the player attempting the action; must not be {@code null}
     * @param action the attempted action; must not be {@code null}
     * @throws InvalidActionException because no actions are allowed after the game is over
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(action, "action must not be null");
        throw new InvalidActionException(player, action, "Game is over, no further actions are allowed.");
    }
}
