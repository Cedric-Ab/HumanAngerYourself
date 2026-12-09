package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;

/**
 * Interface for cards that require a target to be played.
 *
 * @param <T> the type of action that holds the target information
 */
public interface Targeted<T extends Action> {
    /**
     * Determines whether the card requires further targeting based on the current game state and player.
     *
     * @param game   the current game instance; must not be {@code null}
     * @param player the player who is playing the card; must not be {@code null}; must be part of {@code game}
     * @return {@code true} if the card requires further targeting; {@code false} otherwise
     */
    default boolean requiresFurtherTarget(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        return !getPossibleTargets(game, player).isEmpty();
    }

    /**
     * Returns a list of possible targets for the card based on the current game state and player.
     *
     * @param game   the current game instance; must not be {@code null}
     * @param player the player who is playing the card; must not be {@code null}; must be part of {@code game}
     * @return a non-null list of possible targets for the card, possibly empty
     */
    List<T> getPossibleTargets(Game game, Player player);

    /**
     * Sets a target for the card.
     *
     * @param game   the current game instance; must not be {@code null}
     * @param player the player who is playing the card; must not be {@code null}; must be part of {@code game}
     * @param target the target action to set for the card; must not be {@code null}
     */
    void setTarget(Game game, Player player, Action target);
}
