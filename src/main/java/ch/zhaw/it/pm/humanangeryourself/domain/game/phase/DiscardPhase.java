package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.DiscardCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;
import java.util.Objects;

/**
 * Represents a game phase where a player may be required to discard a card.
 * <p>
 * If the player's hand exceeds the configured limit, this phase offers each held card type for discard.
 */
public class DiscardPhase extends NonFlowGamePhase {

    private final Player discardingPlayer;

    /**
     * Creates a new instance of the discard phase associated with the specified game.
     *
     * @param game      the game instance this phase belongs to; must not be {@code null}
     * @param nextPhase the next game phase to transition to after this phase is completed; must not be {@code null}
     * @param player    the player who is currently discarding a card; must not be {@code null}
     */
    public DiscardPhase(Game game, GamePhase nextPhase, Player player) {
        super(game, nextPhase);
        this.discardingPlayer = Objects.requireNonNull(player, "player must not be null");
    }

    /**
     * Checks whether the current player has to discard cards and offers one {@link DiscardCard}
     * per card type in the player's hand if so.
     *
     * @return a wait outcome if a card must be discarded, otherwise a transition to the next phase
     */
    @Override
    public PhaseOutcome process() {
        GameConfig gameConfig = getGame().getConfig();

        List<Card> cards = discardingPlayer.getCards();

        if (cards.size() <= gameConfig.cards().maxHandSize()) {
            return new PhaseOutcome.Transition(getNextPhase());
        } else {
            List<DiscardCard> options = cards.stream()
                    .map(Card::type)
                    .distinct()
                    .map(DiscardCard::new)
                    .toList();
            setDecisionInfo(discardingPlayer, options);
            return new PhaseOutcome.Wait();
        }
    }

    /**
     * Removes the chosen card from the player's hand.
     *
     * @param player the player who made the decision; must not be {@code null}; must be the decision maker
     * @param action the chosen action; must not be {@code null}; must be a {@link DiscardCard}
     * @return the outcome after checking the hand limit again
     * @throws InvalidActionException if the player or the action is not allowed in this phase
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        if (!(action instanceof DiscardCard(CardType cardType))) {
            throw new InvalidActionException(action, "Action is not allowed");
        }

        player.removeCard(cardType);

        return process();
    }
}
