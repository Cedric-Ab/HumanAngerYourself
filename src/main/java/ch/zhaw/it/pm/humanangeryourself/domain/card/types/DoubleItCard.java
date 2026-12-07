package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.HasPreconditions;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;
import java.util.Optional;

/**
 * Hand card that lets an indebted player pass their debt, doubled, on to the
 * next player in turn order.
 */
public class DoubleItCard implements ApplicableCard, HasPreconditions {
    /**
     * Creates a new instance of {@link DoubleItCard}.
     */
    public DoubleItCard() { }

    /**
     * Returns the player after the given one in turn order, wrapping around at the end of the list.
     *
     * @param game   the game the players belong to
     * @param player the player whose successor is looked up
     * @return the next player in turn order
     */
    private static Player nextPlayer(Game game, Player player) {
        List<Player> players = game.getPlayers();
        int nextPlayerIndex = (players.indexOf(player) + 1) % players.size();
        return players.get(nextPlayerIndex);
    }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#DOUBLE_IT}
     */
    @Override
    public CardType type() {
        return CardType.DOUBLE_IT;
    }

    /**
     * Doubles the player's debt, adds it to the balance of the next player in turn
     * order (wrapping around at the end of the player list), and resets the
     * playing player's balance to zero.
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null}, must be part of {@code game}, and must be
     *               in debt
     * @throws ArithmeticException if doubling the debt or adding it to the next player's balance overflows
     */
    @Override
    public void apply(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        assertApplicable(game, player);
        long debtDoubled = Math.multiplyExact(player.getMoney(), 2);
        nextPlayer(game, player).changeBalanceBy(debtDoubled);
        player.resetBalanceToZero();
    }

    /**
     * Returns the player who receives the debt and may therefore block the card.
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @return a non-null optional containing the next player in turn order
     */
    @Override
    public Optional<Player> getDefender(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return Optional.of(nextPlayer(game, player));
    }

    /**
     * Returns whether the card can be played in the current game situation.
     *
     * <p>This is the case if the player is in debt.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who wants to play the card; must not be {@code null} and must be part of {@code game}
     * @return {@code true} if the player is in debt
     */
    @Override
    public boolean isApplicable(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return player.isInDebt();
    }
}
