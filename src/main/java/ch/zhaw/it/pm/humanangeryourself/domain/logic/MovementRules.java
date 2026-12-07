package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import ch.zhaw.it.pm.humanangeryourself.api.action.MovePiece;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.RollModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;
import ch.zhaw.it.pm.humanangeryourself.domain.model.TileType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import static ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;

/**
 * Defines the movement rules for pieces on the game board.
 * <p>
 * Responsible for rolling the die, calculating possible moves, determining when pieces
 * enter their color-specific staircase and determining which pieces must
 * be sent back home.
 */
public class MovementRules {
    private static final int TRACK_LENGTH = 60;

    private static final int START_RED_TILE_ID = 1;
    private static final int START_GREEN_TILE_ID = 46;
    private static final int START_BLUE_TILE_ID = 31;
    private static final int START_YELLOW_TILE_ID = 16;

    private static final int END_RED_TILE_ID = 60;
    private static final int END_GREEN_TILE_ID = 45;
    private static final int END_BLUE_TILE_ID = 30;
    private static final int END_YELLOW_TILE_ID = 15;

    private static final int STAIRCASE_RED_START_ID = 105;
    private static final int STAIRCASE_YELLOW_START_ID = 205;
    private static final int STAIRCASE_BLUE_START_ID = 305;
    private static final int STAIRCASE_GREEN_START_ID = 405;

    private static final int STAIRCASE_RED_END_ID = 114;
    private static final int STAIRCASE_YELLOW_END_ID = 214;
    private static final int STAIRCASE_BLUE_END_ID = 314;
    private static final int STAIRCASE_GREEN_END_ID = 414;

    private static final int FINISH_AREA_ID = 100;

    private static final Random RANDOM = new Random();

    private final Board board;

    /**
     * Creates a new instance of {@code MovementRules} with the given game board.
     *
     * @param board the game board used to determine piece positions and movement; must not be {@code null}
     */
    public MovementRules(Board board) {
        this.board = Objects.requireNonNull(board, "board must not be null");
    }

    /**
     * Simulates a six-sided die roll.
     *
     * @return a new RollResult with the die roll and effective roll equal to the die roll
     */
    public RollResult rollDie() {
        return new RollResult(RANDOM.nextInt(1, 7));
    }

    /**
     * Simulates a die roll with the modifier's multiplier.
     *
     * @param modifier the modifier applied to the roll; must not be {@code null}
     * @return a new RollResult with the die roll
     *         and effective roll equal to the die roll multiplied by the modifier's factor
     */
    public RollResult rollDie(RollModifier modifier) {
        Objects.requireNonNull(modifier, "modifier must not be null");
        return rollDie().applyFactor(modifier.factor());
    }

    /**
     * Checks if all pieces of the given player are in the finish area.
     *
     * @param player the player whose pieces are checked; must not be {@code null}
     * @return {@code true} if all pieces are in the finish area, otherwise {@code false}
     */
    public boolean areAllPiecesInFinishArea(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return player.getPieces().stream()
                .allMatch(piece -> piece.getCurrentTile().getId() == FINISH_AREA_ID);
    }

    /**
     * Determines which pieces must be sent back home when the given piece
     * has landed on its destination tile.
     *
     * <p>
     * Pieces on safe tiles cannot be sent back home, so the result is empty in that case.
     * Otherwise, the pieces of all other players that occupy the same tile as
     * {@code pieceMoved} are returned. Pieces of the moving player are never included.
     *
     * @param pieceMoved the piece that has just moved, its current tile is the destination tile; must not be
     *                   {@code null}
     * @param mover      the player who moved the piece, whose pieces are not sent home; must not be {@code null}
     * @param players    all players of the game, including the moving player; must not be {@code null}; must not
     *                   contain {@code null} elements
     * @return an unmodifiable list of pieces that must be sent back home, empty if there are none
     */
    public List<Piece> piecesToSendBackHome(Piece pieceMoved, Player mover, List<Player> players) {
        Objects.requireNonNull(pieceMoved, "pieceMoved must not be null");
        Objects.requireNonNull(mover, "mover must not be null");
        Objects.requireNonNull(players, "players must not be null");
        players.forEach(player -> Objects.requireNonNull(player, "players must not contain null elements"));
        Tile tile = pieceMoved.getCurrentTile();
        if (tile.isSafe()) {
            return Collections.emptyList();
        }
        return players.stream()
                .filter(player -> player.getColor() != mover.getColor())
                .flatMap(player -> player.getPieces(tile).stream())
                .toList();
    }

    /**
     * Calculates all possible moves for the given player based on the die roll.
     *
     * <p>
     * Pieces in their home area can only enter the board when rolling a 5 or 6.
     * Pieces on the main track can move to their color-specific staircase
     * when passing its endpoint. Pieces already in the staircase move towards
     * the finish area, with excess steps causing them to move backwards.
     *
     * @param player     the player whose possible moves are calculated; must not be {@code null}
     * @param rollResult the result of the die roll, including the effective roll after applying any modifiers;
     *                   must not be {@code null}
     * @return a list of possible move actions
     */
    public List<MovePiece> getPossibleMoves(Player player, RollResult rollResult) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(rollResult, "rollResult must not be null");
        List<MovePiece> possibleActions = new ArrayList<>();
        List<Piece> pieces = player.getPieces();

        for (Piece piece : pieces) {
            getPossibleMoveOfPiece(piece, player, rollResult).ifPresent(possibleActions::add);
        }
        return possibleActions;
    }

    /**
     * Calculates the possible move of a single piece for a given player and die roll.
     *
     * @param piece      the piece whose possible move is calculated
     * @param player     the player whose possible moves are calculated
     * @param rollResult the result of the die roll, including the effective roll after applying any modifiers
     * @return an optional move action, or empty if no move is possible
     */
    private Optional<MovePiece> getPossibleMoveOfPiece(Piece piece, Player player, RollResult rollResult) {
        Optional<MovePiece> moveOutOfHome = canMoveOutOfHome(piece, player, rollResult);
        if (moveOutOfHome.isPresent()) {
            return moveOutOfHome;
        }

        int startTile = piece.getCurrentTile().getId();

        int intermediateDestination = startTile;
        int remainingSteps = rollResult.effectiveRoll();
        while (remainingSteps > 0) {
            Optional<PartialMove> result = partialMove(intermediateDestination, remainingSteps, player);
            if (result.isEmpty()) {
                return Optional.empty();
            }

            intermediateDestination = result.get().intermediateDestination();
            remainingSteps = result.get().remainingSteps();
        }

        return Optional.of(new MovePiece(startTile, intermediateDestination));
    }

    /**
     * Checks if a piece can move out of its home area based on the die roll.
     *
     * @param piece      the piece whose possible move is calculated
     * @param player     the player whose possible moves are calculated
     * @param rollResult the result of the die roll, including the effective roll after applying any modifiers
     * @return an optional move action, or empty if no move is possible
     */
    private Optional<MovePiece> canMoveOutOfHome(Piece piece, Player player, RollResult rollResult) {
        if (piece.getCurrentTile().getType() != TileType.HOME
                || (rollResult.dieRoll() != 5 && rollResult.dieRoll() != 6)) {
            return Optional.empty();
        }

        return Optional.of(new MovePiece(piece.getCurrentTile().getId(), getStartTileId(player)));
    }

    /**
     * Calculates the partial move of a piece on the board for a given player and die roll.
     * <p>
     * A partial move will either:
     *     <ul>
     *         <li>use all remaining steps to move the piece to its final destination</li>
     *         <li>use some of the remaining steps to move the piece to an intermediate destination,
     *             where the movement will behave differently</li>
     *     </ul>
     * </p>
     *
     * @param currentTile the current tile of the piece
     * @param steps       the number of remaining steps to move
     * @param player      the player whose partial move is calculated
     * @return a partial move (new position plus remaining steps), or empty if no move is possible
     */
    private Optional<PartialMove> partialMove(int currentTile, int steps, Player player) {
        TileType currentTileType = board.getTileById(currentTile).getType();

        return switch (currentTileType) {
            case HOME -> Optional.empty(); // any possible moves should have already been handled
            case TRACK, SAFE -> Optional.of(partialMoveOnTrack(currentTile, steps, player));
            case STAIRCASE -> partialMoveOnStaircase(currentTile, steps, player);
            case FINISH_AREA -> Optional.empty(); // no moves allowed from the finish area
        };
    }

    /**
     * Calculates the partial move of a piece on the track for a given player and remaining steps.
     * <p>
     * There are two types of partial moves that can happen on the track:
     * <ul>
     *     <li>A simple move that uses all steps to move along the track.</li>
     *     <li>A move that would enter the staircase instead moves onto the bottom tile of the staircase
     *         and leaves the remaining steps for the next partial move.
     *         If the player is in debt, the partial move ends on this tile.</li>
     * </ul>
     * </p>
     *
     * @param currentTile the current tile of the piece
     * @param steps       the number of remaining steps to move
     * @param player      the player whose partial move is calculated
     * @return a partial move (new position plus remaining steps)
     */
    private PartialMove partialMoveOnTrack(int currentTile, int steps, Player player) {
        int endOfTrack = getEndTileId(player);
        int stepsToEnd = (endOfTrack - currentTile + TRACK_LENGTH) % TRACK_LENGTH;

        if (steps > stepsToEnd) { // when reaching the end of the track...
            if (player.isInDebt()) {
                // ...stick to the bottom of the staircase
                return new PartialMove(getFirstStaircaseTileId(player), 0);
            } else {
                // ...move onto the staircase
                return new PartialMove(getFirstStaircaseTileId(player), steps - stepsToEnd - 1);
            }
        } else {
            // otherwise, simply move along the track for the remaining steps
            return new PartialMove((currentTile + steps - 1) % TRACK_LENGTH + 1, 0);
        }
    }

    /**
     * Calculates the partial move of a piece on the staircase for a given player and remaining steps.
     * <p>
     * When the player is in debt, pieces on the staircase cannot move.
     * Otherwise, there are three types of partial moves that can happen on a staircase:
     * <ul>
     *     <li>A move that uses all steps to reach the finish area.</li>
     *     <li>A move with too many steps to enter the finish area instead moves onto the top tile of the staircase
     *         and leaves the remaining steps for the next partial move.</li>
     *     <li>A move starting on the top tile (and has at least two steps left) will step into the finish area
     *         and move back down the staircase.
     *         It stops when it runs out of steps or reaches the bottom of the staircase,
     *         where it leaves the remaining steps for the next partial move.</li>
     * </ul>
     * </p>
     *
     * @param currentTile the current tile of the piece
     * @param steps       the number of remaining steps to move
     * @param player      the player whose partial move is calculated
     * @return a partial move (new position plus remaining steps), or an empty optional if there is no move
     */
    private Optional<PartialMove> partialMoveOnStaircase(int currentTile, int steps, Player player) {
        int topOfStaircase = getLastStaircaseTileId(player);
        int stepsToFinish = topOfStaircase - currentTile + 1; // number of steps to reach the finish area

        if (player.isInDebt()) {
            return Optional.empty(); // no moves allowed on staircase for players in debt
        } else if (steps == stepsToFinish) { // only with the exact roll and no debt...
            return Optional.of(new PartialMove(FINISH_AREA_ID, 0)); // ...may you enter the finish area
        } else if (currentTile == topOfStaircase) { // only when starting at the top of the staircase...
            steps -= 2; // ...use two steps to move onto the finish area and back
            // then move down the staircase, but stop the partial move when reaching the bottom of the staircase
            int bottomOfStaircase = getFirstStaircaseTileId(player);
            int stepsToBottom = topOfStaircase - bottomOfStaircase;

            int stepsTaken = Math.min(steps, stepsToBottom); // number of steps this partial move will use up
            return Optional.of(new PartialMove(currentTile - stepsTaken, steps - stepsTaken));
        } else {
            // move up the staircase, but stop the partial move at the top of the staircase
            int stepsTaken = Math.min(steps, stepsToFinish - 1); // number of steps this partial move will use up
            return Optional.of(new PartialMove(currentTile + stepsTaken, steps - stepsTaken));
        }
    }

    /**
     * Returns the starting tile ID corresponding to the given player's color.
     *
     * @param player the player whose starting tile is required
     * @return the ID of the player's starting tile
     */
    private int getStartTileId(Player player) {
        return switch (player.getColor()) {
            case RED -> START_RED_TILE_ID;
            case BLUE -> START_BLUE_TILE_ID;
            case GREEN -> START_GREEN_TILE_ID;
            case YELLOW -> START_YELLOW_TILE_ID;
        };
    }

    /**
     * Returns the endpoint tile ID of the main track for the given player's color.
     *
     * @param player the player whose track endpoint is required
     * @return the ID of the player's track endpoint
     */
    private int getEndTileId(Player player) {
        return switch (player.getColor()) {
            case RED -> END_RED_TILE_ID;
            case YELLOW -> END_YELLOW_TILE_ID;
            case BLUE -> END_BLUE_TILE_ID;
            case GREEN -> END_GREEN_TILE_ID;
        };
    }

    /**
     * Returns the first tile ID of the staircase corresponding to the given player's color.
     *
     * @param player the player whose staircase is required
     * @return the ID of the first staircase tile
     */
    private int getFirstStaircaseTileId(Player player) {
        return switch (player.getColor()) {
            case RED -> STAIRCASE_RED_START_ID;
            case YELLOW -> STAIRCASE_YELLOW_START_ID;
            case BLUE -> STAIRCASE_BLUE_START_ID;
            case GREEN -> STAIRCASE_GREEN_START_ID;
        };
    }

    /**
     * Returns the last tile ID of the staircase corresponding to the given player's color.
     *
     * @param player the player whose staircase is required
     * @return the ID of the last staircase tile
     */
    private int getLastStaircaseTileId(Player player) {
        return switch (player.getColor()) {
            case RED -> STAIRCASE_RED_END_ID;
            case YELLOW -> STAIRCASE_YELLOW_END_ID;
            case BLUE -> STAIRCASE_BLUE_END_ID;
            case GREEN -> STAIRCASE_GREEN_END_ID;
        };
    }

    private record PartialMove(int intermediateDestination, int remainingSteps) { }
}
