package ch.zhaw.it.pm.humanangeryourself.domain.card;

import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

/**
 * Interface representing a card that can be countered by other players.
 */
public interface Counterable extends Card {
    /**
     * Returns the player who is defending against the counterable action.
     *
     * @return the defending player
     */
    Player getDefender();
}
