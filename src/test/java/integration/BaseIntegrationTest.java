package integration;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.EndTurn;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.MovePiece;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.DecisionInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.GameSnapshot;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PlayerInfo;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for integration tests
 * that provides utility methods for interacting with the game controller and game state.
 */
@SuppressWarnings("SameParameterValue")
public abstract class BaseIntegrationTest {
    private final RiggedController controller = new RiggedController();

    // region First Level: Getters

    protected GameSnapshot getSnapshot(PlayerColor viewer) {
        return controller.getSnapshot(viewer);
    }

    protected GameSnapshot getSnapshot() {
        return controller.getSnapshot();
    }

    protected DecisionInfo getDecision() {
        return controller.getDecision();
    }

    protected Game getGame() {
        return controller.getGame();
    }

    protected GameConfig getConfig() {
        return controller.getConfig();
    }

    // endregion

    // region First Level: Methods for rigging

    protected void setRollDieResult(int result) {
        controller.setRollDieResult(result);
    }

    protected void setRollDieResult(int result, Class<? extends ActionModifier.RollModifier> modifier) {
        controller.setRollDieResult(result, modifier);
    }

    protected void setGambleResult(long money) {
        controller.setGambleResult(money);
    }

    protected void setGambleResult(long money, Class<? extends ActionModifier.GambleModifier> modifier) {
        controller.setGambleResult(money, modifier);
    }

    protected void setGambleResult(CardType cardType) {
        controller.setGambleResult(cardType);
    }

    protected void setGambleResult(CardType cardType, Class<? extends ActionModifier.GambleModifier> modifier) {
        controller.setGambleResult(cardType, modifier);
    }

    // endregion

    // region First Level: Submit

    /**
     * Submits an action to the game controller.
     *
     * @param action the action to submit
     */
    protected void submitUnchecked(Action action) {
        controller.submit(decider(), action);
    }

    /**
     * Submits an action to the game controller and checks if the action is valid.
     * <p>
     * Use when the given action is expected to be valid.
     *
     * @param action the action to submit
     * @throws IllegalStateException if the action is not valid for the current decision
     */
    protected void submitChecked(Action action) {
        if (!availableActions().contains(action)) {
            throw new IllegalStateException("Test is outdated. Current decision does not allow action: " + action);
        }

        controller.submit(decider(), action);
    }

    // endregion

    // region Second Level: Helper Methods for accessing Snapshot etc.

    protected PlayerColor decider() {
        return getDecision().decider();
    }

    protected List<? extends Action> availableActions() {
        return getDecision().availableActions();
    }

    protected PlayerInfo getPlayerInfo(PlayerColor color) {
        return getSnapshot().players().stream()
                .filter(playerInfo -> playerInfo.color() == color)
                .findFirst()
                .orElseThrow();
    }

    protected PlayerInfo getDeciderInfo() {
        return getPlayerInfo(decider());
    }

    protected List<MovePiece> getMoveActions() {
        return availableActions().stream()
                .filter(MovePiece.class::isInstance)
                .map(MovePiece.class::cast)
                .toList();
    }

    protected MovePiece getMoveAction(int startTile) {
        return getMoveActions().stream()
                .filter(move -> move.startTile() == startTile)
                .findFirst()
                .orElseThrow();
    }

    // endregion

    // region Second Level: Helper Methods for submitting actions

    protected void rollNumber(int roll) {
        setRollDieResult(roll);
        submitChecked(new Roll());
    }

    protected void gamble(long money) {
        setGambleResult(money);
        submitChecked(new Gamble());
    }

    protected void gamble(CardType cardType) {
        setGambleResult(cardType);
        submitChecked(new Gamble());
    }

    protected void endTurn() {
        submitChecked(new EndTurn());
    }

    /**
     * Rushes through a primary action by setting the gamble result to 0 and submitting a Gamble action.
     */
    protected void rushThroughPrimaryAction() {
        gamble(0);
    }

    /**
     * Rushes through a turn by setting the gamble result to 0 and submitting a Gamble and EndTurn action.
     * <p>
     * This method is used to quickly progress through a turn in the game for testing purposes.
     * Use this method when you want to skip the details of a turn and move on to the next player's turn.
     */
    protected void rushThroughTurn() {
        rushThroughPrimaryAction();
        endTurn();
    }

    protected void rollAndMoveFromTile(int startTile, int roll) {
        setPieceOntoTile(getFirstPiece(), startTile);
        rollNumber(roll);
        submitChecked(getMoveAction(startTile));
    }

    // endregion

    protected Player getCurrentPlayer() {
        return getGame().getPlayer(decider());
    }

    protected List<Piece> getPieces() {
        return new ArrayList<>(
                getCurrentPlayer()
                        .getPieces()
        );
    }

    protected Piece getFirstPiece() {
        return getPieces()
                .getFirst();
    }

    protected void setPieceOntoTile(Piece piece, int tileID) {
        Tile tile = getGame().getBoard().getTileById(tileID);
        piece.moveTo(tile);
    }
}
