package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Optional;

/**
 * A card whose effect is applied to the game when a player plays it.
 * <p>
 * Cards that need further input implement {@link Targeted}, cards that can only be played
 * under certain conditions implement {@link HasPreconditions}. If the card attacks another
 * player, that player (see {@link #getDefender(Game, Player)}) may block it with a
 * {@link Block} card, in which case {@link #apply(Game, Player)} is not called.
 */
public non-sealed interface ApplicableCard extends Card {
    @Override
    CardType type();

    /**
     * Applies the effect of this card.
     *
     * <p>Called once the card was played, all required targets are selected and the card
     * was not blocked.</p>
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @throws InvalidActionException if the effect cannot be applied in the current game state
     */
    void apply(Game game, Player player);

    /**
     * Returns the player who is attacked by this card and may therefore block it.
     *
     * @param game   the game in which the card is played; must not be {@code null}
     * @param player the player who plays the card; must not be {@code null} and must be part of {@code game}
     * @return a non-null optional containing the attacked player, or empty if the card attacks nobody
     */
    default Optional<Player> getDefender(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return Optional.empty();
    }

}
