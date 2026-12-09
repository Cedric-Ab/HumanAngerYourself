package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.PlayCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Block;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.HasPreconditions;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Game phase at the very start of a turn.
 * <p>
 * The current player can roll the die, gamble or play a card.
 * Rolling continues with the {@link ChooseMovePhase}, gambling with the {@link GamblingPhase}.
 * Playing a card enters the {@link ActionCardPhase}, followed by the {@link PrimaryActionChoicePhase}.
 */
public class StartOfTurnPhase extends GamePhaseBase {
    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public StartOfTurnPhase(Game game) {
        super(game);
    }

    /**
     * Offers the current player {@link Roll}, {@link Gamble}, and playable cards.
     *
     * @return a wait outcome for the player's decision
     */
    @Override
    public PhaseOutcome process() {
        List<Action> availableActions = new ArrayList<>();
        availableActions.add(new Roll());
        availableActions.add(new Gamble());
        availableActions.addAll(
                getCurrentPlayer().getCards().stream()
                        .filter(this::isCardPlayable)
                        .map(Card::type)
                        .map(PlayCard::new)
                        .toList()
        );
        setDecisionInfo(getCurrentPlayer(), availableActions);
        return new PhaseOutcome.Wait();
    }

    private boolean isCardPlayable(Card card) {
        if (card instanceof Block) {
            return false;
        }
        if (card instanceof HasPreconditions withPreconditions) {
            return withPreconditions.isApplicable(getGame(), getCurrentPlayer());
        }
        return true;
    }

    /**
     * Handles the player's choice and moves on to the matching phase.
     *
     * @param player the player who made the decision; must not be {@code null}; must be the decision maker
     * @param action the chosen action; must not be {@code null}; must be {@link Roll}, {@link Gamble}, or
     *               {@link PlayCard}
     * @return a transition to the phase matching the chosen action
     * @throws InvalidActionException if the player or action is not allowed in this phase
     * @throws IllegalStateException if the available action list contains an unsupported action
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        GamePhase nextPhase = switch (action) {
            case Roll ignored -> new ChooseMovePhase(getGame());
            case Gamble ignored -> new GamblingPhase(getGame());
            case PlayCard(CardType card) -> playCard(player, player.getCard(card));
            default -> throw new IllegalStateException("Unexpected available action type: " + action.getClass().getName());
        };

        return new PhaseOutcome.Transition(nextPhase);
    }

    private GamePhase playCard(Player player, Card card) {
        ActionCardPhase cardPhase = new ActionCardPhase(getGame(), new PrimaryActionChoicePhase(getGame()),
                player, card);
        player.removeCard(card);
        return cardPhase;
    }
}
