package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

/**
 * Instant card that awards the configured amount of money to the player who drew it.
 */
public class JackpotCard implements ApplicableCard {
    /**
     * Creates a jackpot card.
     */
    public JackpotCard() {
    }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#JACKPOT}
     */
    @Override
    public CardType type() {
        return CardType.JACKPOT;
    }

    /**
     * Adds the configured jackpot amount to the player's balance.
     *
     * @param game   the game in which the card is drawn; must not be {@code null}
     * @param player the player whose balance is increased; must not be {@code null} and must be part of {@code game}
     */
    @Override
    public void apply(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        player.changeBalanceBy(game.getConfig().cards().jackpot());
    }
}
