package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;

import java.util.Objects;

/**
 * Represents a game phase that transitions to a specified next phase after completion.
 * <p>
 * The game phase does not know or decide what the next phase is,
 * but it is provided with a reference to the next phase during construction.
 * This allows for flexible game flow management.
 */
public abstract class NonFlowGamePhase extends GamePhaseBase {

    private final GamePhase nextPhase;

    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game      the game instance this phase belongs to; must not be {@code null}
     * @param nextPhase the next game phase to transition to after this phase is completed; must not be {@code null}
     */
    public NonFlowGamePhase(Game game, GamePhase nextPhase) {
        super(game);
        this.nextPhase = Objects.requireNonNull(nextPhase, "nextPhase must not be null");
    }

    /**
     * Returns the next game phase to transition to after this phase is completed.
     *
     * @return the next game phase
     */
    public GamePhase getNextPhase() {
        return nextPhase;
    }
}
