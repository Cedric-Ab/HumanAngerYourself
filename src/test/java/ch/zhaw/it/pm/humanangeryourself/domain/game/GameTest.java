package ch.zhaw.it.pm.humanangeryourself.domain.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerSetup;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.Economy;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.GamblingRules;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.MovementRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link Game} and for creating a game with {@link GameFactory}.
 * The game itself is tested with mocked rules and board, so that only {@link Game} is under test.
 */
class GameTest {

    private final GameConfig config = GameConfig.defaults();
    private final MovementRules movementRules = mock(MovementRules.class);
    private final GamblingRules gamblingRules = mock(GamblingRules.class);
    private final Economy economy = mock(Economy.class);
    private final Board board = mock(Board.class);

    private Player red;
    private Player yellow;
    private Player blue;
    private Game game;

    /**
     * Creates a game directly with the given players and the mocked rules and board.
     */
    private Game gameWith(Player... players) {
        return new Game(config, movementRules, gamblingRules, economy, board, List.of(players));
    }

    /**
     * Creates a player with the given color, no money and no pieces.
     */
    private static Player player(PlayerColor color) {
        return new Player(color.name(), color, 0, List.of());
    }

    @BeforeEach
    void setUp() {
        red = player(PlayerColor.RED);
        yellow = player(PlayerColor.YELLOW);
        blue = player(PlayerColor.BLUE);
        game = gameWith(red, yellow, blue);
    }

    /**
     * The game keeps the configuration, rules and board it was created with.
     */
    @Test
    void keepsGivenParts() {
        assertSame(config, game.getConfig());
        assertSame(movementRules, game.getMovementRules());
        assertSame(gamblingRules, game.getGamblingRules());
        assertSame(economy, game.getEconomy());
        assertSame(board, game.getBoard());
        assertEquals(List.of(red, yellow, blue), game.getPlayers());
    }

    /**
     * The first player starts, then the players take turns in the given order and start over.
     */
    @Test
    void turnsFollowPlayerOrder() {
        assertSame(red, game.getTurn().getPlayer());

        game.nextTurn();
        assertSame(yellow, game.getTurn().getPlayer());

        game.nextTurn();
        assertSame(blue, game.getTurn().getPlayer());

        game.nextTurn();
        assertSame(red, game.getTurn().getPlayer());
    }

    /**
     * The result of the last player is gone when the next turn starts.
     */
    @Test
    void newTurnHasNoResult() {
        game.getTurn().setPrimaryActionResult(new RollResult(3));

        game.nextTurn();

        assertNull(game.getTurn().getPrimaryActionResult());
    }

    /**
     * Buying a card from an NPC only counts for the current turn.
     */
    @Test
    void newTurnAllowsNpcCard() {
        assertFalse(game.getTurn().hasBoughtNpcCard());

        game.getTurn().markNpcCardBought();
        assertTrue(game.getTurn().hasBoughtNpcCard());

        game.nextTurn();
        assertFalse(game.getTurn().hasBoughtNpcCard());
    }

    /**
     * The game finds each player by their color.
     */
    @Test
    void findsPlayerByColor() {
        assertSame(red, game.getPlayer(PlayerColor.RED));
        assertSame(yellow, game.getPlayer(PlayerColor.YELLOW));
        assertSame(blue, game.getPlayer(PlayerColor.BLUE));
    }

    /**
     * Asking for a color nobody plays fails.
     */
    @Test
    void unusedColorFails() {
        assertThrows(IllegalArgumentException.class, () -> game.getPlayer(PlayerColor.GREEN));
    }

    /**
     * Nobody has won a new game.
     */
    @Test
    void startsWithoutWinner() {
        assertTrue(game.getWinner().isEmpty());
    }

    /**
     * The game remembers who has won.
     */
    @Test
    void remembersWinner() {
        game.setAsWinner(red);

        assertSame(red, game.getWinner().orElseThrow());
    }

    /**
     * After someone has won, there are no more turns.
     */
    @Test
    void noTurnAfterWin() {
        game.setAsWinner(red);

        assertThrows(IllegalStateException.class, game::nextTurn);
    }

    /**
     * Someone who doesn't play in this game can't win it, even with the color of a player.
     */
    @Test
    void foreignPlayerCannotWin() {
        Player stranger = player(PlayerColor.RED);

        assertThrows(IllegalArgumentException.class, () -> game.setAsWinner(stranger));
        assertTrue(game.getWinner().isEmpty());
    }

    /**
     * Two and four players are the limits.
     */
    @Test
    void acceptsTwoToFourPlayers() {
        assertEquals(2, gameWith(red, blue).getPlayers().size());
        assertEquals(4, gameWith(red, yellow, blue, player(PlayerColor.GREEN)).getPlayers().size());
    }

    /**
     * Nobody can play alone.
     */
    @Test
    void rejectsTooFewPlayers() {
        assertThrows(IllegalArgumentException.class, () -> gameWith());
        assertThrows(IllegalArgumentException.class, () -> gameWith(red));
    }

    /**
     * Two players can't have the same color.
     */
    @Test
    void rejectsDuplicateColors() {
        assertThrows(IllegalArgumentException.class, () -> gameWith(red, player(PlayerColor.RED)));
    }

    /**
     * Creating a game with {@link GameFactory}, which builds the board and the players.
     */
    @Nested
    class FactoryTest {

        /**
         * Creates a game with the factory and one player for each of the given colors.
         */
        private Game createGame(PlayerColor... colors) {
            List<PlayerSetup> setups = Stream.of(colors)
                    .map(color -> new PlayerSetup(color.name(), color))
                    .toList();
            return GameFactory.create(config, setups);
        }

        /**
         * The players are sorted in the order of the board, whatever order they were given in.
         */
        @Test
        void sortsPlayersByBoardOrder() {
            Game created = createGame(PlayerColor.BLUE, PlayerColor.RED, PlayerColor.YELLOW);

            assertEquals(List.of(PlayerColor.RED, PlayerColor.YELLOW, PlayerColor.BLUE),
                    created.getPlayers().stream().map(Player::getColor).toList());
            assertEquals(PlayerColor.RED, created.getTurn().getPlayer().getColor());
        }

        /**
         * Players start with the configured money, no cards and all pieces on their home tiles.
         */
        @Test
        void playersStartAtHome() {
            Game created = createGame(PlayerColor.RED, PlayerColor.BLUE);

            for (Player player : created.getPlayers()) {
                assertEquals(config.startMoney(), player.getMoney());
                assertTrue(player.getCards().isEmpty());
                assertEquals(created.getBoard().getHomeTiles(player.getColor()),
                        player.getPieces().stream().map(Piece::getCurrentTile).toList());
            }
        }

        /**
         * The factory uses the board and rules it is given instead of creating new ones.
         */
        @Test
        void usesGivenBoardAndRules() {
            Board realBoard = GameFactory.createBoard(config);
            List<PlayerSetup> setups = List.of(new PlayerSetup("Red", PlayerColor.RED),
                    new PlayerSetup("Blue", PlayerColor.BLUE));

            Game created = GameFactory.create(config, realBoard, setups, movementRules, gamblingRules);

            assertSame(realBoard, created.getBoard());
            assertSame(movementRules, created.getMovementRules());
            assertSame(gamblingRules, created.getGamblingRules());
        }

        /**
         * Invalid player setups are rejected by the factory as well.
         */
        @Test
        void rejectsInvalidSetups() {
            assertThrows(IllegalArgumentException.class, () -> createGame(PlayerColor.RED));
            assertThrows(IllegalArgumentException.class, () -> createGame(PlayerColor.RED, PlayerColor.RED));
        }
    }
}
