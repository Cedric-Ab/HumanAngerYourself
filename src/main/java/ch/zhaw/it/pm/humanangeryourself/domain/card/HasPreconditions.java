package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

/**
 * Interface for cards that have preconditions to be applied in the game.
 */
public interface HasPreconditions {
    /**
     * Checks if the card can be applied in the current game state for the given player.
     *
     * @param game   the game on which the card is being applied; must not be {@code null}
     * @param player the player attempting to apply the card; must not be {@code null}; must be part of {@code game}
     * @return {@code true} if the card can be applied; {@code false} otherwise
     */
    boolean isApplicable(Game game, Player player);

    /**
     * Asserts that the card can be applied in the current game state for the given player.
     *
     * @param game   the game on which the card is being applied; must not be {@code null}
     * @param player the player attempting to apply the card; must not be {@code null}; must be part of {@code game}
     * @throws IllegalStateException if the card cannot be applied
     * @see #isApplicable(Game, Player)
     */
    default void assertApplicable(Game game, Player player) {
        Card.requirePlayerInGame(game, player);
        if (!isApplicable(game, player)) {
            throw new IllegalStateException("Card cannot be applied because preconditions are not met.");
        }
    }
}
