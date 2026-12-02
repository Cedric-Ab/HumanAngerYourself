package integration;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerSetup;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.DecisionInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.GameSnapshot;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.game.GameController;
import ch.zhaw.it.pm.humanangeryourself.domain.game.GameFactory;
import ch.zhaw.it.pm.humanangeryourself.domain.game.GameObserver;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.GamblingRules;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.MovementRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.service.SnapshotFactory;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;

/**
 * A rigged game controller that allows for controlling the results of die rolls and gambling spins.
 */
public class RiggedController extends GameController {
    private final MovementRules movementRules;
    private final GamblingRules gamblingRules;

    private RiggedController(Game game) {
        super(game);

        movementRules = game.getMovementRules();
        gamblingRules = game.getGamblingRules();
    }

    public RiggedController() {
        this(createGame());
    }

    private static Game createGame() {
        GameConfig config = GameConfig.defaults();
        Board board = GameFactory.createBoard(config);

        MovementRules movementRules = new MovementRules(config, board);
        GamblingRules gamblingRules = new GamblingRules(config.gambling());

        return GameFactory.create(config, board, List.of(
                new PlayerSetup("Player RED", PlayerColor.RED),
                new PlayerSetup("Player YELLOW", PlayerColor.YELLOW),
                new PlayerSetup("Player BLUE", PlayerColor.BLUE),
                new PlayerSetup("Player GREEN", PlayerColor.GREEN)
        ), spy(movementRules), spy(gamblingRules));
    }

    @Override
    public void addObserver(GameObserver observer) {
        throw new UnsupportedOperationException("Adding observers is not supported");
    }

    @Override
    public void submit(PlayerColor color, Action action) {
        super.submit(color, action);
    }

    @Override
    public DecisionInfo getDecision() {
        return super.getDecision();
    }

    /**
     * Returns the game instance managed by this controller.
     * <p>
     * Should only be used to arrange the game state for testing purposes.
     * Do not use to inspect the game state, use {@link #getSnapshot()} instead,
     * as else we're no longer testing the public interface of the game controller.
     *
     * @return the game instance managed by this controller
     */
    @Override
    public Game getGame() {
        return super.getGame();
    }

    public GameConfig getConfig() {
        return getGame().getConfig();
    }

    public GameSnapshot getSnapshot(PlayerColor viewer) {
        return SnapshotFactory.create(this, viewer);
    }

    public GameSnapshot getSnapshot() {
        return getSnapshot(PlayerColor.RED);
    }

    public void setRollDieResult(int result) {
        doReturn(result)
                .when(movementRules).rollDie();
        doThrow(new IllegalStateException("Movement rules were called with an unexpected modifier"))
                .when(movementRules).rollDie(any());
    }

    public void setRollDieResult(int result, Class<? extends ActionModifier.RollModifier> modifier) {
        doReturn(result)
                .when(movementRules).rollDie(any(modifier));
        doThrow(new IllegalStateException("Movement rules were called without the expected modifier"))
                .when(movementRules).rollDie();
    }

    public void setGambleResult(PrimaryActionResult.GambleResult result) {
        doReturn(result)
                .when(gamblingRules).spin();
        doThrow(new IllegalStateException("Gambling rules were called with an unexpected modifier"))
                .when(gamblingRules).spin(any());
    }

    public void setGambleResult(PrimaryActionResult.GambleResult result,
                                Class<? extends ActionModifier.GambleModifier> modifier) {
        doReturn(result)
                .when(gamblingRules).spin(any(modifier));
        doThrow(new IllegalStateException("Gambling rules were called without the expected modifier"))
                .when(gamblingRules).spin();
    }

    public void setGambleResult(long money) {
        PrimaryActionResult.GambleResult result = new PrimaryActionResult.GambleResult.MoneyResult(money);
        setGambleResult(result);
    }

    public void setGambleResult(long money, Class<? extends ActionModifier.GambleModifier> modifier) {
        PrimaryActionResult.GambleResult result = new PrimaryActionResult.GambleResult.MoneyResult(money);
        setGambleResult(result, modifier);
    }

    public void setGambleResult(CardType cardType) {
        PrimaryActionResult.GambleResult result = new PrimaryActionResult.GambleResult.CardResult(cardType);
        setGambleResult(result);
    }

    public void setGambleResult(CardType cardType, Class<? extends ActionModifier.GambleModifier> modifier) {
        PrimaryActionResult.GambleResult result = new PrimaryActionResult.GambleResult.CardResult(cardType);
        setGambleResult(result, modifier);
    }
}
