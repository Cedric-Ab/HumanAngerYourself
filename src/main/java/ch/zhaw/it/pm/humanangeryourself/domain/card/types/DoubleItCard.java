package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.HasPreconditions;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;

/**
 * Hand card that lets an indebted player pass their debt, doubled, on to the
 * next player in turn order.
 */
public class DoubleItCard implements ApplicableCard, HasPreconditions {

    /**
     * Doubles the player's debt, adds it to the balance of the next player in turn
     * order (wrapping around at the end of the player list), and resets the
     * playing player's balance to zero.
     *
     * @param game   the game in which the card is played
     * @param player the player who plays the card; must be in debt
     * @throws InvalidActionException if the player's balance is positive, i.e. the
     *                                player is not in debt
     */
    @Override
    public void apply(Game game, Player player) {
        long debtDoubled = player.getMoney() * 2;
        List<Player> players = game.getPlayers();
        int currentPlayerIndex = players.indexOf(player);
        int nextPlayerIndex = (currentPlayerIndex + 1) % players.size();
        players.get(nextPlayerIndex).changeBalanceBy(debtDoubled);
        player.resetBalanceToZero();
    }

    @Override
    public CardType type() {
        return CardType.DOUBLE_IT;
    }

    @Override
    public boolean isApplicable(Game game, Player player) {
        return player.isInDebt();
    }
}
