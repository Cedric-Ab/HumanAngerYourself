package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.TargetPiece;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.HasPreconditions;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Targeted;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Hand card that swaps the position of one of the player's own pieces with a piece of another player.
 *
 * <p>The player has to select exactly two pieces, in this order, via
 * {@link Targeted#setTarget(Game, Player, Action)}: first one of their own pieces, then a piece
 * of another player. Only pieces on unsafe tiles can be switched, so nobody can be teleported
 * out of a home slot, into a staircase or onto the finish.</p>
 *
 * <p>The card can only be played if {@link #isApplicable(Game, Player)} returns {@code true}.</p>
 */
public class SwitchCard implements ApplicableCard, HasPreconditions, Targeted<TargetPiece> {
    /**
     * Number of pieces that have to be selected before the card can be applied.
     */
    private static final int REQUIRED_TARGETS = 2;

    /**
     * The pieces selected so far, in the order of selection: the player's own piece first,
     * the piece of another player second.
     */
    private final List<TargetPiece> selectedPieces = new ArrayList<>();

    /**
     * Creates a new switch card. The selected pieces are empty at first.
     */
    public SwitchCard() { }

    /**
     * Returns whether the piece may be switched. Pieces on safe tiles (home, staircase,
     * finish, safe spaces) are excluded.
     *
     * @param piece the piece to check
     * @return {@code true} if the piece stands on an unsafe tile
     */
    private static boolean isSwitchable(Piece piece) {
        return !piece.getCurrentTile().isSafe();
    }

    /**
     * Looks up the piece described by the target and checks that it can be switched.
     *
     * @param game   the game the piece belongs to
     * @param target the selected piece
     * @return the piece on the target tile
     * @throws InvalidActionException if the owner has no piece on that tile
     *                                or the piece stands on a safe tile
     */
    private static Piece findSwitchablePiece(Game game, TargetPiece target) {
        Piece piece = game.getPlayer(target.targetPlayer())
                .getPiece(game.getBoard().getTileById(target.targetTile()))
                .orElseThrow(() -> new InvalidActionException(
                        "no piece of " + target.targetPlayer() + " on tile " + target.targetTile()));

        if (!isSwitchable(piece)) {
            throw new InvalidActionException(
                    "piece on tile " + target.targetTile() + " is on a safe tile and cannot be switched");
        }
        return piece;
    }

    /**
     * Returns whether the player has at least one piece on an unsafe tile.
     *
     * @param player the player to check
     * @return {@code true} if at least one piece of the player can be switched
     */
    private static boolean hasSwitchablePiece(Player player) {
        return player.getPieces().stream().anyMatch(SwitchCard::isSwitchable);
    }

    /**
     * Exchanges the current tiles of the two pieces.
     *
     * @param first  the first piece
     * @param second the second piece
     */
    private static void swapTiles(Piece first, Piece second) {
        Tile firstTile = first.getCurrentTile();
        Tile secondTile = second.getCurrentTile();

        first.moveTo(secondTile);
        second.moveTo(firstTile);
    }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#SWITCH}
     */
    @Override
    public CardType type() {
        return CardType.SWITCH;
    }

    /**
     * Swaps the tiles of the two selected pieces.
     *
     * <p>Both pieces are looked up and validated before anything is moved, so the game
     * stays unchanged if the action is invalid. The validation is repeated here because the
     * state of the game may have changed since the pieces were selected.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @throws InvalidActionException if fewer than two pieces were selected, the first piece does
     *                                not belong to the player, the second piece belongs to the
     *                                player, a selected piece does not exist or one of them
     *                                stands on a safe tile
     */
    @Override
    public void apply(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        if (requiresFurtherTarget(game, player)) {
            throw new InvalidActionException("two pieces must be selected before the card can be applied");
        }

        TargetPiece own = selectedPieces.get(0);
        TargetPiece other = selectedPieces.get(1);

        if (own.targetPlayer() != player.getColor()) {
            throw new InvalidActionException("the first piece must belong to the player who plays the card");
        }
        if (other.targetPlayer() == player.getColor()) {
            throw new InvalidActionException("the second piece must belong to another player");
        }

        Piece first = findSwitchablePiece(game, own);
        Piece second = findSwitchablePiece(game, other);

        swapTiles(first, second);
    }

    /**
     * Returns the player whose piece is switched away and who may therefore block the card:
     * the owner of the first selected piece that does not belong to the playing player.
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @return a non-null optional containing the attacked player, or empty if no selected piece belongs to another
     *         player
     */
    @Override
    public Optional<Player> getDefender(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return selectedPieces.stream()
                .map(TargetPiece::targetPlayer)
                .filter(color -> color != player.getColor())
                .findFirst()
                .map(game::getPlayer);
    }

    /**
     * Returns whether the card can be played in the current game situation.
     *
     * <p>This is the case if the player has at least one piece on an unsafe tile and at least one
     * other player has one as well. Otherwise there would be nothing to switch.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who wants to play the card; must not be {@code null} and must be part of {@code game}
     * @return {@code true} if the player and at least one opponent have a switchable piece
     */
    @Override
    public boolean isApplicable(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        boolean hasOwnPiece = hasSwitchablePiece(player);
        boolean hasOpponentPiece = game.getPlayers().stream()
                .filter(other -> other != player)
                .anyMatch(SwitchCard::hasSwitchablePiece);

        return hasOwnPiece && hasOpponentPiece;
    }

    /**
     * Returns whether the player still has to select a piece before the card can be applied.
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @return {@code true} if fewer than two pieces have been selected so far
     */
    @Override
    public boolean requiresFurtherTarget(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return selectedPieces.size() < REQUIRED_TARGETS;
    }

    /**
     * Returns all pieces that can be selected next.
     *
     * <p>As long as no piece has been selected, these are the player's own pieces on unsafe tiles.
     * After the first selection, these are the pieces of all other players on unsafe tiles.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @return an unmodifiable list of the selectable pieces, empty if there are none
     */
    @Override
    public List<TargetPiece> getPossibleTargets(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        boolean selectingOwn = selectedPieces.isEmpty();

        return game.getPlayers().stream()
                .filter(owner -> selectingOwn == (owner == player))
                .flatMap(owner -> owner.getPieces().stream()
                        .filter(SwitchCard::isSwitchable)
                        .map(piece -> new TargetPiece(owner.getColor(), piece.getCurrentTile().getId())))
                .toList();
    }

    /**
     * Selects the next piece for the switch.
     *
     * <p>The first piece must be one of the player's own pieces, the second one a piece of another
     * player. Both must stand on an unsafe tile. In other words, the target has to be contained in
     * {@link #getPossibleTargets(Game, Player)}.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @param target the piece to select; must not be {@code null} and must be a currently selectable
     *               {@link TargetPiece}
     * @throws InvalidActionException if the target is not a {@link TargetPiece}, two pieces have
     *                                already been selected or the piece is not one of the currently
     *                                selectable pieces (wrong owner, safe tile, unknown piece or
     *                                already selected)
     */
    @Override
    public void setTarget(Game game, Player player, Action target) {
        Card.requirePlayerInGame(game, player);
        Objects.requireNonNull(target, "target must not be null");
        if (!(target instanceof TargetPiece targetPiece)) {
            throw new InvalidActionException("target must be a piece");
        }
        if (selectedPieces.size() >= REQUIRED_TARGETS) {
            throw new InvalidActionException("enough targets have been selected");
        }
        if (!getPossibleTargets(game, player).contains(targetPiece)) {
            throw new InvalidActionException("illegal move");
        }

        selectedPieces.add(targetPiece);
    }
}
