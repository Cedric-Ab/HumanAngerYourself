package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.TargetPiece;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings({"SameParameterValue", "FieldCanBeLocal"})
class SwitchCardTest {

    private static final int RED_TILE_ID = 5;
    private static final int RED_TILE_2_ID = 6;
    private static final int BLUE_TILE_ID = 20;
    private static final int GREEN_TILE_ID = 30;

    private SwitchCard card;
    private Game game;
    private Board board;

    private Player currentPlayer;

    private Player redPlayer;
    private Player bluePlayer;
    private Player greenPlayer;

    private Piece redPiece;
    private Piece redPiece2;
    private Piece bluePiece;
    private Piece greenPiece;

    private Tile redTile;
    private Tile redTile2;
    private Tile blueTile;
    private Tile greenTile;

    private TargetPiece redTarget;
    private TargetPiece redTarget2;
    private TargetPiece blueTarget;
    private TargetPiece greenTarget;

    private static Tile tile(int id, boolean safe) {
        Tile tile = mock(Tile.class);
        when(tile.getId()).thenReturn(id);
        when(tile.isSafe()).thenReturn(safe);
        return tile;
    }

    private static Piece pieceOn(Tile tile) {
        Piece piece = mock(Piece.class);
        when(piece.getCurrentTile()).thenReturn(tile);
        return piece;
    }

    private static Player player(PlayerColor color, Piece... pieces) {
        Player player = mock(Player.class);
        when(player.getColor()).thenReturn(color);
        when(player.getPieces()).thenReturn(List.of(pieces));
        for (Piece piece : pieces) {
            when(player.getPiece(piece.getCurrentTile())).thenReturn(Optional.of(piece));
        }
        return player;
    }

    @BeforeEach
    void setUp() {
        card = new SwitchCard();
        game = mock(Game.class);
        board = mock(Board.class);

        redTile = tile(RED_TILE_ID, false);
        redTile2 = tile(RED_TILE_2_ID, false);
        blueTile = tile(BLUE_TILE_ID, false);
        greenTile = tile(GREEN_TILE_ID, false);

        redPiece = pieceOn(redTile);
        redPiece2 = pieceOn(redTile2);
        bluePiece = pieceOn(blueTile);
        greenPiece = pieceOn(greenTile);

        redPlayer = player(PlayerColor.RED, redPiece, redPiece2);
        bluePlayer = player(PlayerColor.BLUE, bluePiece);
        greenPlayer = player(PlayerColor.GREEN, greenPiece);
        currentPlayer = redPlayer;

        when(game.getBoard()).thenReturn(board);
        when(game.getPlayers()).thenReturn(List.of(redPlayer, bluePlayer, greenPlayer));
        when(game.getPlayer(PlayerColor.RED)).thenReturn(redPlayer);
        when(game.getPlayer(PlayerColor.BLUE)).thenReturn(bluePlayer);
        when(game.getPlayer(PlayerColor.GREEN)).thenReturn(greenPlayer);

        when(board.getTileById(RED_TILE_ID)).thenReturn(redTile);
        when(board.getTileById(RED_TILE_2_ID)).thenReturn(redTile2);
        when(board.getTileById(BLUE_TILE_ID)).thenReturn(blueTile);
        when(board.getTileById(GREEN_TILE_ID)).thenReturn(greenTile);

        redTarget = new TargetPiece(PlayerColor.RED, RED_TILE_ID);
        redTarget2 = new TargetPiece(PlayerColor.RED, RED_TILE_2_ID);
        blueTarget = new TargetPiece(PlayerColor.BLUE, BLUE_TILE_ID);
        greenTarget = new TargetPiece(PlayerColor.GREEN, GREEN_TILE_ID);
    }

    @Nested
    class Type {

        @Test
        void typeIsSwitch() {
            assertEquals(CardType.SWITCH, card.type());
        }
    }

    @Nested
    class IsApplicable {

        @Test
        void isApplicableIfOwnAndOpponentPieceAreSwitchable() {
            assertTrue(card.isApplicable(game, currentPlayer));
        }

        @Test
        void isNotApplicableIfNoOwnPieceIsSwitchable() {
            when(redTile.isSafe()).thenReturn(true);
            when(redTile2.isSafe()).thenReturn(true);

            assertFalse(card.isApplicable(game, currentPlayer));
        }

        @Test
        void isNotApplicableIfNoOpponentPieceIsSwitchable() {
            when(blueTile.isSafe()).thenReturn(true);
            when(greenTile.isSafe()).thenReturn(true);

            assertFalse(card.isApplicable(game, currentPlayer));
        }

        @Test
        void isApplicableIfOnlyOneOpponentHasSwitchablePiece() {
            when(blueTile.isSafe()).thenReturn(true);

            assertTrue(card.isApplicable(game, currentPlayer));
        }
    }

    @Nested
    class RequiresFurtherTarget {

        @Test
        void requiresFurtherTargetWithoutSelection() {
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void requiresFurtherTargetWithOneSelection() {
            card.setTarget(game, currentPlayer, redTarget);

            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void requiresNoFurtherTargetWithTwoSelections() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);

            assertFalse(card.requiresFurtherTarget(game, currentPlayer));
        }
    }

    @Nested
    class SetTarget {

        @Test
        void acceptsOwnPieceFirstAndOpponentPieceSecond() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);

            assertFalse(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsThirdTarget() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, greenTarget));
            assertFalse(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsWrongActionType() {
            Action other = mock(Action.class);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, other));
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsOpponentPieceAsFirstTarget() {
            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, blueTarget));
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsOwnPieceAsSecondTarget() {
            card.setTarget(game, currentPlayer, redTarget);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, redTarget2));
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsSamePieceTwice() {
            card.setTarget(game, currentPlayer, redTarget);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, redTarget));
        }

        @Test
        void rejectsOwnPieceOnSafeTile() {
            when(redTile.isSafe()).thenReturn(true);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, redTarget));
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsOpponentPieceOnSafeTile() {
            card.setTarget(game, currentPlayer, redTarget);
            when(blueTile.isSafe()).thenReturn(true);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, blueTarget));
            assertTrue(card.requiresFurtherTarget(game, currentPlayer));
        }

        @Test
        void rejectsPieceThatDoesNotExist() {
            TargetPiece unknown = new TargetPiece(PlayerColor.RED, 99);

            assertThrows(InvalidActionException.class,
                    () -> card.setTarget(game, currentPlayer, unknown));
        }
    }

    @Nested
    class Apply {

        @Test
        void swapsTilesOfOwnAndOpponentPiece() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);

            card.apply(game, currentPlayer);

            verify(redPiece).moveTo(blueTile);
            verify(bluePiece).moveTo(redTile);
        }

        @Test
        void withoutTargetsThrows() {
            assertThrows(InvalidActionException.class, () -> card.apply(game, currentPlayer));
        }

        @Test
        void withOnlyOneTargetThrowsAndMovesNothing() {
            card.setTarget(game, currentPlayer, redTarget);

            assertThrows(InvalidActionException.class, () -> card.apply(game, currentPlayer));
            verify(redPiece, never()).moveTo(any());
            verify(bluePiece, never()).moveTo(any());
        }

        @Test
        void throwsIfPieceDisappearedAfterSelectionAndMovesNothing() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);
            when(bluePlayer.getPiece(blueTile)).thenReturn(Optional.empty());

            assertThrows(InvalidActionException.class, () -> card.apply(game, currentPlayer));
            verify(redPiece, never()).moveTo(any());
        }

        @Test
        void throwsIfOwnPieceBecameSafeAfterSelectionAndMovesNothing() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);
            when(redTile.isSafe()).thenReturn(true);

            assertThrows(InvalidActionException.class, () -> card.apply(game, currentPlayer));
            verify(redPiece, never()).moveTo(any());
            verify(bluePiece, never()).moveTo(any());
        }

        @Test
        void throwsIfOpponentPieceBecameSafeAfterSelectionAndMovesNothing() {
            card.setTarget(game, currentPlayer, redTarget);
            card.setTarget(game, currentPlayer, blueTarget);
            when(blueTile.isSafe()).thenReturn(true);

            assertThrows(InvalidActionException.class, () -> card.apply(game, currentPlayer));
            verify(redPiece, never()).moveTo(any());
            verify(bluePiece, never()).moveTo(any());
        }
    }

    @Nested
    class GetPossibleTargets {

        @Test
        void firstSelectionOffersOnlyOwnPieces() {
            assertEquals(List.of(redTarget, redTarget2), card.getPossibleTargets(game, currentPlayer));
        }

        @Test
        void firstSelectionExcludesOwnPiecesOnSafeTiles() {
            when(redTile.isSafe()).thenReturn(true);

            assertEquals(List.of(redTarget2), card.getPossibleTargets(game, currentPlayer));
        }

        @Test
        void secondSelectionOffersOnlyPiecesOfOtherPlayers() {
            card.setTarget(game, currentPlayer, redTarget);

            assertEquals(List.of(blueTarget, greenTarget), card.getPossibleTargets(game, currentPlayer));
        }

        @Test
        void secondSelectionExcludesOpponentPiecesOnSafeTiles() {
            card.setTarget(game, currentPlayer, redTarget);
            when(blueTile.isSafe()).thenReturn(true);

            assertEquals(List.of(greenTarget), card.getPossibleTargets(game, currentPlayer));
        }

        @Test
        void isEmptyIfNoOwnPieceIsSwitchable() {
            when(redTile.isSafe()).thenReturn(true);
            when(redTile2.isSafe()).thenReturn(true);

            assertTrue(card.getPossibleTargets(game, currentPlayer).isEmpty());
        }

        @Test
        void isEmptyIfNoOpponentPieceIsSwitchable() {
            card.setTarget(game, currentPlayer, redTarget);
            when(blueTile.isSafe()).thenReturn(true);
            when(greenTile.isSafe()).thenReturn(true);

            assertTrue(card.getPossibleTargets(game, currentPlayer).isEmpty());
        }

        @Test
        void cannotBeModified() {
            assertThrows(UnsupportedOperationException.class,
                    () -> card.getPossibleTargets(game, currentPlayer).add(redTarget));
        }
    }
}
