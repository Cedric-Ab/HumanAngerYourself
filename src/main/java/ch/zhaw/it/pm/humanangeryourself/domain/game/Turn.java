package ch.zhaw.it.pm.humanangeryourself.domain.game;

import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A single turn of the game, belonging to one player.
 */
public class Turn {

    /**
     * The player whose turn it is.
     */
    private final @NotNull Player player;
    /**
     * The result of the last primary action (may be null if no action was performed yet)
     */
    private @Nullable PrimaryActionResult primaryActionResult;

    private @Nullable ActionModifier actionModifier;

    /**
     * Whether the player has already bought a card from an NPC in this turn (allowed once per turn).
     */
    private boolean npcCardBought;

    /**
     * Creates a new turn for the given player.
     *
     * @param player the player whose turn it is
     */
    public Turn(@NotNull Player player) {
        this.player = player;
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return the player of this turn
     */
    public @NotNull Player getPlayer() {
        return player;
    }

    /**
     * Returns the result of the last primary action performed by the player during this turn.
     *
     * @return the result of the last primary action, or {@code null} if no action was performed yet
     */
    public @Nullable PrimaryActionResult getPrimaryActionResult() {
        return primaryActionResult;
    }

    /**
     * Sets the result of the last primary action performed by the player during this turn.
     *
     * @param primaryActionResult the result of the last primary action, must not be {@code null}
     */
    public void setPrimaryActionResult(@NotNull PrimaryActionResult primaryActionResult) {
        this.primaryActionResult = primaryActionResult;
    }

    /**
     * Returns the modifier played during this turn, if any.
     *
     * @return the action modifier, or {@code null} if none has been played
     */
    public @Nullable ActionModifier getActionModifier() {
        return actionModifier;
    }

    /**
     * Stores the modifier for this turn, replacing any previous modifier.
     *
     * @param actionModifier the modifier to store
     */
    public void setActionModifier(@NotNull ActionModifier actionModifier) {
        this.actionModifier = java.util.Objects.requireNonNull(actionModifier);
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

    // TODO: add effect stuff
}
