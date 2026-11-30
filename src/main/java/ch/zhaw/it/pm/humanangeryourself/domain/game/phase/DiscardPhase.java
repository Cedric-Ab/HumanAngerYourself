package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.DiscardCard;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a game phase where a player may be required to discard a card.
 * <p>
 * This phase is responsible for handling the discarding action of the specified player.
 * The phase can optionally restrict a certain card from being discarded.
 */
public class DiscardPhase extends NonFlowGamePhase {

    private final @NotNull Player discardingPlayer;

    /**
     * Creates a new instance of the discard phase associated with the specified game.
     *
     * @param game      the game instance this phase belongs to
     * @param nextPhase the next game phase to transition to after this phase is completed
     * @param player    the  player who is currently discarding a card
     */
    public DiscardPhase(@NotNull Game game, @NotNull GamePhase nextPhase, @NotNull Player player) {
        super(game, nextPhase);
        this.discardingPlayer = player;
    }

    /**
     * /**
     * Checks whether the current player has to discard cards and offers one {@link DiscardCard}
     * per card type in the player's hand if so.
     *
     * @return this phase if a card has to be discarded, otherwise the next phase
     */
    @Override
    public @NotNull GamePhase process() {
        {
            GameConfig gameConfig = getGame().getConfig();

            List<Card> cards = discardingPlayer.getCards();

            if (cards.size() <= gameConfig.maxHandSize()) {
                return getNextPhase();
            } else {
                List<DiscardCard> possibleCardDiscards = discardingPlayer.getCards().stream()
                        .map(Card::type)
                        .map(DiscardCard::new)
                        .toList();

                setDecisionInfo(discardingPlayer, possibleCardDiscards);
                return this;
            }
        }
    }

    /**
     * Removes the chosen card from the player's hand.
     *
     * @param player the player who made the decision
     * @param action the chosen action, must be a {@link DiscardCard}
     * @return a new discard phase, which checks the hand limit again
     * @throws IllegalArgumentException if the action is not available in this phase
     * @throws IllegalArgumentException if the player attempting the action is not the discarding player
     */
    @Override
    public @NotNull GamePhase handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        if (!(action instanceof DiscardCard(CardType cardType))) {
            throw new IllegalArgumentException("Action is not available in this phase.");
        }

        player.removeCard(player.getCard(cardType));

        return process();
    }
}
