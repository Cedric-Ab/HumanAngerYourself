package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Block;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Targeted;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Phase in which a player plays an action card.
 *
 * <p>The phase first collects all targets the card needs. If the card can be blocked, the
 * attacked player (the defender) automatically blocks it once if they hold a block card.
 * A block cannot be blocked again. A blocked card has no effect, otherwise it is applied.</p>
 */
public class ActionCardPhase extends NonFlowGamePhase {
    private final Player player;
    private final Card actionCard;

    private boolean blocksResolved = false;
    private boolean blocked = false;

    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game       the game instance this phase belongs to
     * @param nextPhase  the next game phase to transition to after this phase is completed
     * @param player     the player who is playing the action card in this phase
     * @param actionCard the action card that is being played in this phase;
     *                   must be either an ApplicableCard or an ActionModifier
     */
    public ActionCardPhase(@NotNull Game game, @NotNull GamePhase nextPhase, Player player, Card actionCard) {
        super(game, nextPhase);

        if (!(actionCard instanceof ApplicableCard || actionCard instanceof ActionModifier)) {
            throw new IllegalArgumentException("Action card must be either an ApplicableCard or an ActionModifier.");
        }

        this.player = player;
        this.actionCard = actionCard;
    }

    /**
     * Removes a block card from the player's hand, if they hold one.
     *
     * @param holder the player who has to react
     * @return the removed block card, or empty if the player holds none
     */
    private static Optional<Block> takeBlock(Player holder) {
        Optional<Block> block = holder.getCards().stream()
                .filter(Block.class::isInstance)
                .map(Block.class::cast)
                .findFirst();
        block.ifPresent(holder::removeCard);
        return block;
    }

    /**
     * Processes the phase up to the point where a decision of the player is required.
     *
     * <p>If the card still needs a target, the possible targets are offered to the player and this
     * phase is returned. Otherwise, the defender gets the chance to block and, unless the card was
     * blocked, the card is applied.</p>
     *
     * @return this phase if the player still has to select a target, otherwise the next phase
     */
    @Override
    public @NotNull GamePhase process() {
        if (actionCard instanceof Targeted<?> targeted && targeted.requiresFurtherTarget(getGame(), player)) {
            setDecisionInfo(player, targeted.getPossibleTargets(getGame(), player));
            return this;
        } else {
            resolveBlocks();
            return applyCard();
        }
    }

    /**
     * Applies the card unless it was blocked.
     *
     * @return the next phase
     */
    private GamePhase applyCard() {
        if (blocked) {
            return getNextPhase();
        }

        if (actionCard instanceof ApplicableCard applicableCard) {
            applicableCard.apply(getGame(), player);
        }

        if (actionCard instanceof ActionModifier modifier) {
            getGame().getTurn().setActionModifier(modifier);
            GamePhase gamePhase = getNextPhase().process();
            if (gamePhase != getNextPhase()) {
                throw new IllegalStateException("Next phase should not be skipped before forced action is applied.");
            }
            return getNextPhase().handle(player, modifier.forcedAction());
        } else {
            return getNextPhase();
        }
    }

    /**
     * Handles the selection of a target for the played card and continues processing.
     *
     * @param player the player making the action, must be the player who has to decide
     * @param action the selected target
     * @return this phase if another target is required, otherwise the next phase
     * @throws IllegalStateException if the played card does not take any targets
     */
    @Override
    public @NotNull GamePhase handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        if (!(actionCard instanceof Targeted<?> targeted)) {
            throw new IllegalStateException("Action card does not require a target.");
        }

        targeted.setTarget(getGame(), player, action);

        return process();
    }

    /**
     * Lets the defender block the card once, if they hold a block card. The block card is
     * removed from the defender's hand and the card is marked as blocked. Does nothing if the card
     * cannot be blocked or has no defender. Runs only once per phase.
     */
    private void resolveBlocks() {
        if (blocksResolved) {
            return;
        }
        blocksResolved = true;

        if (!actionCard.type().isBlockable()) {
            return;
        }
        if (!(actionCard instanceof ApplicableCard applicableCard)) {
            return;
        }
        Optional<Player> defender = applicableCard.getDefender(getGame(), player);
        if (defender.isEmpty()) {
            return;
        }

        blocked = takeBlock(defender.get()).isPresent();
    }
}
