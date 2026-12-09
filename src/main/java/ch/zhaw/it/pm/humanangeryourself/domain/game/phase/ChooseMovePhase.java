package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.MovePiece;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.RollModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Turn;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.MovementRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;

import java.util.List;

/**
 * Game phase in which the current player rolls the die and chooses which piece to move.
 * <p>
 * After the chosen move is executed, pieces that were displaced are sent back home
 * and the game continues with the {@link EndOfTurnPhase}.
 */
public class ChooseMovePhase extends GamePhaseBase {
    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public ChooseMovePhase(Game game) {
        super(game);
    }

    /**
     * Rolls the die for the current player and determines all moves that are possible with the rolled number.
     * <p>
     * The possible moves are published as the decision the current player has to make.
     *
     * @return a transition if no moves are possible, otherwise a wait outcome
     */
    @Override
    public PhaseOutcome process() {
        MovementRules movementRules = getMovementRules();
        Turn turn = getTurn();

        RollResult rollResult;
        if (turn.getActionModifier() instanceof RollModifier modifier) {
            rollResult = movementRules.rollDie(modifier);
            turn.clearActionModifier();
        } else {
            rollResult = movementRules.rollDie();
        }

        turn.setPrimaryActionResult(rollResult);

        List<MovePiece> possibleMoves = movementRules.getPossibleMoves(getCurrentPlayer(), rollResult);
        if (possibleMoves.isEmpty()) {
            return new PhaseOutcome.Transition(new EndOfTurnPhase(getGame()));
        }
        setDecisionInfo(getCurrentPlayer(), possibleMoves);

        return new PhaseOutcome.Wait();
    }

    /**
     * Executes the move chosen by the player. The piece is moved to the target tile and all pieces from other players
     * on the same tile are sent back home.
     *
     * @param player the player who made the decision; must not be {@code null}; must be the decision maker
     * @param action the chosen action; must not be {@code null}; must be an available {@link MovePiece}
     * @return a transition to the phase that follows the move
     * @throws InvalidActionException           if the player or action is not allowed in this phase
     * @throws java.util.NoSuchElementException if the player has no piece on the start tile
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        if (!(action instanceof MovePiece(int startTileID, int targetTileID))) {
            throw new InvalidActionException(action, "Action is not available in this phase.");
        }

        Tile startTile = getTileById(startTileID);
        Tile endTile = getTileById(targetTileID);

        Piece piece = player.getPiece(startTile).orElseThrow();

        piece.moveTo(endTile);

        List<Piece> piecesToSendBackHome = getMovementRules()
                .piecesToSendBackHome(piece, player, getGame().getPlayers());
        piecesToSendBackHome.forEach(Piece::sendHome);

        if (getMovementRules().areAllPiecesInFinishArea(getCurrentPlayer())) {
            return new PhaseOutcome.Transition(new GameOverPhase(getGame(), getCurrentPlayer()));
        }

        if (!(getTurn().getPrimaryActionResult() instanceof RollResult rollResult)) {
            throw new IllegalStateException("There is no RollResult even though the player just moved");
        }
        if (rollResult.dieRoll() == 6) {
            return new PhaseOutcome.Transition(new RollAgainPhase(getGame()));
        }

        return new PhaseOutcome.Transition(new EndOfTurnPhase(getGame()));
    }
}
