package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Counter;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Targeted;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Phase in which a player plays an action card.
 *
 * <p>The phase first collects all targets the card needs. If the card can be countered, the
 * attacked player (the defender) automatically blocks it once if they hold a counter card.
 * A block cannot be countered again. A blocked card has no effect, otherwise it is applied.</p>
 */
public class ActionCardPhase extends NonFlowGamePhase {
    private final Player player;
    private final ApplicableCard actionCard;
    private boolean countersResolved = false;
    private boolean blocked = false;

    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game       the game instance this phase belongs to
     * @param nextPhase  the next game phase to transition to after this phase is completed
     * @param player     the player who is playing the action card in this phase
     * @param actionCard the action card that is being played in this phase
     */
    public ActionCardPhase(@NotNull Game game, @NotNull GamePhase nextPhase, Player player, ApplicableCard actionCard) {
        super(game, nextPhase);
        this.player = player;
        this.actionCard = actionCard;
    }

    /**
     * Processes the phase up to the point where a decision of the player is required.
     *
     * <p>If the card still needs a target, the possible targets are offered to the player and this
     * phase is returned. Otherwise the defender gets the chance to block and, unless the card was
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
            resolveCounters();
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

        actionCard.apply(getGame(), player);

        if (actionCard instanceof ActionModifier modifier) {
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
     * Lets the defender block the card once, if they hold a counter card. The counter card is
     * removed from the defender's hand and the card is marked as blocked. Does nothing if the card
     * cannot be countered or has no defender. Runs only once per phase.
     */
    private void resolveCounters() {
        if (countersResolved) {
            return;
        }
        countersResolved = true;

        if (!actionCard.type().isCounterable()) {
            return;
        }
        Optional<Player> defender = actionCard.getDefender(getGame(), player);
        if (defender.isEmpty()) {
            return;
        }

        blocked = takeCounter(defender.get()).isPresent();
    }

    /**
     * Removes a counter card from the player's hand, if they hold one.
     *
     * @param holder the player who has to react
     * @return the removed counter card, or empty if the player holds none
     */
    private static Optional<Counter> takeCounter(Player holder) {
        Optional<Counter> counter = holder.getCards().stream()
                .filter(Counter.class::isInstance)
                .map(Counter.class::cast)
                .findFirst();
        counter.ifPresent(holder::removeCard);
        return counter;
    }
}
