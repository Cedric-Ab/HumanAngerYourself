package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Targeted;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;

public class ActionCardPhase extends NonFlowGamePhase {
    private final Player player;
    private final Card actionCard;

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

    @Override
    public @NotNull GamePhase process() {
        if (actionCard instanceof Targeted<?> targeted && targeted.requiresFurtherTarget(getGame(), player)) {
            setDecisionInfo(player, targeted.getPossibleTargets(getGame(), player));
            return this;
        } else {
            // TODO: implement countering

            return applyCard();
        }
    }

    private GamePhase applyCard() {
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

    @Override
    public @NotNull GamePhase handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        if (!(actionCard instanceof Targeted<?> targeted)) {
            throw new IllegalStateException("Action card does not require a target.");
        }

        targeted.setTarget(action);

        return process();
    }
}
