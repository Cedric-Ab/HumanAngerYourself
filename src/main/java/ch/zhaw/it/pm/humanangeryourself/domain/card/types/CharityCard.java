package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

/**
 * Instant card that deducts the configured amount of money from the player who drew it.
 */
public class CharityCard implements ApplicableCard {
    /**
     * Creates a charity card using the default configuration.
     */
    public CharityCard() {
    }

    /**
     * Returns the type of this card.
     *
     * @return {@link CardType#CHARITY}
     */
    @Override
    public CardType type() {
        return CardType.CHARITY;
    }

    /**
     * Deducts the configured charity amount from the player's balance.
     *
     * @param game   the game in which the card is drawn; must not be {@code null}
     * @param player the player whose balance is reduced; must not be {@code null} and must be part of {@code game}
     */
    @Override
    public void apply(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        player.changeBalanceBy(-game.getConfig().cards().charity());
    }
}
