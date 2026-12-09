package ch.zhaw.it.pm.humanangeryourself.domain.game;

import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Objects;

/**
 * A single turn of the game, belonging to one player.
 */
public class Turn {

    /**
     * The player whose turn it is.
     */
    private final Player player;
    /**
     * The result of the last primary action (can be null if no action was performed yet).
     */
    private PrimaryActionResult primaryActionResult;

    private ActionModifier actionModifier;

    /**
     * Whether the player has already bought a card from an NPC in this turn (allowed once per turn).
     */
    private boolean npcCardBought;

    /**
     * Creates a new turn for the given player.
     *
     * @param player the player whose turn it is; must not be {@code null}
     */
    public Turn(Player player) {
        this.player = Objects.requireNonNull(player, "player must not be null");
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return the player of this turn
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the result of the last primary action performed by the player during this turn.
     *
     * @return the result of the last primary action, or {@code null} if no action was performed yet
     */
    public PrimaryActionResult getPrimaryActionResult() {
        return primaryActionResult;
    }

    /**
     * Sets the result of the last primary action performed by the player during this turn.
     *
     * @param primaryActionResult the result of the last primary action; must not be {@code null}
     */
    public void setPrimaryActionResult(PrimaryActionResult primaryActionResult) {
        this.primaryActionResult = Objects.requireNonNull(primaryActionResult,
                "primaryActionResult must not be null");
    }

    /**
     * Returns the modifier played during this turn, if any.
     *
     * @return the action modifier, or {@code null} if none has been played
     */
    public ActionModifier getActionModifier() {
        return actionModifier;
    }

    /**
     * Stores the modifier for this turn, replacing any previous modifier.
     *
     * @param actionModifier the modifier to store; must not be {@code null}
     */
    public void setActionModifier(ActionModifier actionModifier) {
        this.actionModifier = Objects.requireNonNull(actionModifier, "actionModifier must not be null");
    }

    /**
     * Clears the action modifier after it has been applied.
     */
    public void clearActionModifier() {
        actionModifier = null;
    }

    /**
     * Returns whether the player has already bought a card from an NPC in this turn.
     *
     * @return {@code true} if an NPC card was bought, then no further NPC card may be bought this turn
     */
    public boolean hasBoughtNpcCard() {
        return npcCardBought;
    }

    /**
     * Remembers that the player has bought a card from an NPC in this turn.
     */
    public void markNpcCardBought() {
        npcCardBought = true;
    }
}
