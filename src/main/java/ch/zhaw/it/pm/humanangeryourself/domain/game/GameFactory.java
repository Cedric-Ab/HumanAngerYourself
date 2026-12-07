package ch.zhaw.it.pm.humanangeryourself.domain.game;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerSetup;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.config.NpcConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.Economy;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.GamblingRules;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.MovementRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Npc;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Creates a {@link Game} from the players entered on the start screen.
 * <p>
 * Keeps the setup logic out of {@link Game}, which only manages the game state.
 */
public final class GameFactory {

    /**
     * Utility class, no instances.
     */
    private GameFactory() { }

    /**
     * Creates a new game.
     * <p>
     * The players are put into turn order by the position of their color on the board,
     * each player gets the start money and four pieces on their home tiles.
     *
     * @param config       settings for start money, rules and limits; must not be {@code null}
     * @param playerSetups name and color of every player, in any order; must not be {@code null}; must not contain
     *                     {@code null} elements; must contain between 2 and 4 setups; colors must be distinct
     * @return a new game, ready for the first turn
     * @see Game#Game(GameConfig, MovementRules, GamblingRules, Economy, Board, List)
     */
    public static Game create(GameConfig config, List<PlayerSetup> playerSetups) {
        Objects.requireNonNull(config, "config must not be null");
        playerSetups = List.copyOf(Objects.requireNonNull(playerSetups, "playerSetups must not be null"));
        Board board = createBoard(config);
        List<Player> players = playerSetups.stream()
                .sorted(Comparator.comparingInt(setup -> board.getQuarterOf(setup.color())))
                .map(setup -> createPlayer(setup, board, config.startMoney()))
                .toList();
        return new Game(config, new MovementRules(board), new GamblingRules(config.gambling()),
                new Economy(config), board, players);
    }

    /**
     * Creates a new game with the given configuration, board, players and rules.
     *
     * @param config        settings for start money, rules and limits; must not be {@code null}
     * @param board         the board to use for the game; must not be {@code null}
     * @param playerSetups  name and color of every player, in any order; must not be {@code null}; must not contain
     *                      {@code null} elements; must contain between 2 and 4 setups; colors must be distinct
     * @param movementRules movement rules to use for the game; must not be {@code null}
     * @param gamblingRules gambling rules to use for the game; must not be {@code null}
     * @return a new game, ready for the first turn
     * @see Game#Game(GameConfig, MovementRules, GamblingRules, Economy, Board, List)
     */
    public static Game create(GameConfig config, Board board, List<PlayerSetup> playerSetups,
                              MovementRules movementRules, GamblingRules gamblingRules) {
        Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(board, "board must not be null");
        playerSetups = List.copyOf(Objects.requireNonNull(playerSetups, "playerSetups must not be null"));
        Objects.requireNonNull(movementRules, "movementRules must not be null");
        Objects.requireNonNull(gamblingRules, "gamblingRules must not be null");
        List<Player> players = playerSetups.stream()
                .sorted(Comparator.comparingInt(setup -> board.getQuarterOf(setup.color())))
                .map(setup -> createPlayer(setup, board, config.startMoney()))
                .toList();
        return new Game(config, movementRules, gamblingRules, new Economy(config), board, players);
    }

    /**
     * Creates the board with the NPC shops from the configuration.
     *
     * @param config settings that contain the NPC shops; must not be {@code null}
     * @return a new board with the configured NPCs on their tiles
     * @throws IllegalArgumentException if an NPC is configured on a tile that does not exist or is not a safe space
     */
    public static Board createBoard(GameConfig config) {
        Objects.requireNonNull(config, "config must not be null");
        Map<Integer, Npc> npcsByTileId = config.npcs().stream()
                .collect(Collectors.toMap(NpcConfig::tile, npc -> new Npc(npc.name(), npc.offers())));
        return new Board(npcsByTileId);
    }

    /**
     * Creates a player with the start money and one piece on each home tile of the player's color.
     * Each piece gets the id of its home tile, so every piece on the board has its own id.
     *
     * @param setup      name and color of the player
     * @param board      board that provides the home tiles
     * @param startMoney money the player starts with
     * @return the new player
     */
    private static Player createPlayer(PlayerSetup setup, Board board, long startMoney) {
        List<Piece> pieces = board.getHomeTiles(setup.color()).stream()
                .map(Piece::new)
                .toList();
        return new Player(setup.name(), setup.color(), startMoney, pieces);
    }
}
