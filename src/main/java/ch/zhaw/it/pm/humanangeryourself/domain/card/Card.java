package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.BlockCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.CharityCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.DoubleItCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.JackpotCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.MoneyTigerCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.SpeedBoostCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.SwitchCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.TryAgainCard;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Objects;

/**
 * Represents a card in the game.
 * <p>
 * Each card has a specific type.
 */
public sealed interface Card permits ActionModifier, ApplicableCard, Block {
    /**
     * Constructs a {@code Card} object from the given {@link CardType}.
     * <p>
     * This is the inverse lookup of {@link Card#type()},
     * i.e. {@code someType == Card.fromType(someType).type()} should always be true.
     *
     * @param type the {@link CardType} of the card to create; must not be {@code null}
     * @return a non-null {@code Card} object representing the specified card type
     */
    static Card fromType(CardType type) {
        Objects.requireNonNull(type, "type must not be null");
        return switch (type) {
            case BLOCK -> new BlockCard();
            case CHARITY -> new CharityCard();
            case DOUBLE_IT -> new DoubleItCard();
            case JACKPOT -> new JackpotCard();
            case MONEY_TIGER -> new MoneyTigerCard();
            case SPEED_BOOST -> new SpeedBoostCard();
            case SWITCH -> new SwitchCard();
            case TRY_AGAIN -> new TryAgainCard();
        };
    }

    /**
     * Checks that the game and player are non-null and that the player belongs to the game.
     *
     * @param game   the game; must not be {@code null}
     * @param player the player; must not be {@code null} and must be part of {@code game}
     */
    static void requirePlayerInGame(Game game, Player player) {
        Objects.requireNonNull(game, "game must not be null");
        Objects.requireNonNull(player, "player must not be null");
        if (!game.getPlayers().contains(player)) {
            throw new IllegalArgumentException("player must be part of the game");
        }
    }

    /**
     * Returns the type of this card.
     *
     * @return the {@link CardType} of this card
     */
    CardType type();
}
