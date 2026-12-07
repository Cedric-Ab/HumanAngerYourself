package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier.GambleModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ApplicableCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Turn;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.GamblingRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.Objects;

/**
 * Game phase in which the current player gambles.
 * <p>
 * Depending on the gambling settings, the player wins or loses money or receives a card.
 */
public class GamblingPhase extends GamePhaseBase {
    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public GamblingPhase(Game game) {
        super(game);
    }

    /**
     * Carries out the gamble and applies its result for the current player.
     *
     * @return a transition to the phase that handles the result
     */
    @Override
    public PhaseOutcome process() {
        GamblingRules gamblingRules = getGamblingRules();
        Turn turn = getTurn();

        GambleResult result;
        if (turn.getActionModifier() instanceof GambleModifier modifier) {
            result = gamblingRules.spin(modifier);
        } else {
            result = gamblingRules.spin();
        }

        turn.setPrimaryActionResult(result);

        GamePhase nextPhase = switch (result) {
            case GambleResult.MoneyResult m -> {
                getCurrentPlayer().changeBalanceBy(m.amount());
                yield createEndOfTurnPhase();
            }
            case GambleResult.CardResult c -> applyCardResult(c);
        };

        return new PhaseOutcome.Transition(nextPhase);
    }

    private EndOfTurnPhase createEndOfTurnPhase() {
        return new EndOfTurnPhase(getGame());
    }

    private GamePhase applyCardResult(GambleResult.CardResult cardResult) {
        if (cardResult.cardType().isInstant()) {
            Card card = Card.fromType(cardResult.cardType());
            if (!(card instanceof ApplicableCard))
                throw new IllegalStateException("Card type " + card.type() + " is not an applicable card.");
            return new ActionCardPhase(getGame(), createEndOfTurnPhase(), getCurrentPlayer(), card);
        } else {
            getCurrentPlayer().addCard(Card.fromType(cardResult.cardType()));
            return new DiscardPhase(getGame(), createEndOfTurnPhase(), getCurrentPlayer());
        }
    }

    /**
     * Handles a decision of the player during gambling.
     *
     * @param player the player attempting to make a decision; must not be {@code null}
     * @param action the attempted action; must not be {@code null}
     * @throws IllegalCallerException because this phase does not handle player input
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(action, "action must not be null");
        throw new IllegalCallerException("GamblingPhase cannot handle player input");
    }
}
