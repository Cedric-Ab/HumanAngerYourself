package ch.zhaw.it.pm.humanangeryourself.domain.model;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A player with money, action cards and pieces.
 */
public class Player {
    private final String name;
    private final PlayerColor color;
    private final List<Card> cards = new ArrayList<>();
    private final List<Piece> pieces;
    private long money;

    /**
     * Creates a new player without any cards.
     *
     * @param name   name of the player; must not be {@code null}
     * @param color  color of the player; must not be {@code null}
     * @param money  starting money
     * @param pieces pieces of the player; must not be {@code null}; must not contain {@code null} elements
     */
    public Player(String name, PlayerColor color, long money, List<Piece> pieces) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.color = Objects.requireNonNull(color, "color must not be null");
        this.money = money;
        this.pieces = new ArrayList<>(List.copyOf(Objects.requireNonNull(pieces, "pieces must not be null")));
    }

    /**
     * Returns the name of the player.
     *
     * @return the player's name, never {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the color of the player.
     *
     * @return the player's color, never {@code null}
     */
    public PlayerColor getColor() {
        return color;
    }

    // region Money

    /**
     * Returns the player's current money.
     * <p>
     * The value is negative if the player is in debt.
     *
     * @return the current balance
     */
    public long getMoney() {
        return money;
    }

    /**
     * Returns whether the player has a negative balance.
     *
     * @return {@code true} if the player's money is below zero
     */
    public boolean isInDebt() {
        return money < 0;
    }

    /**
     * Changes the player's money by the given amount.
     * <p>
     * A negative amount removes money; the balance can become negative to represent debt.
     *
     * @param amount amount to add; may be negative
     * @throws ArithmeticException if the resulting balance overflows a {@code long}
     */
    public void changeBalanceBy(long amount) {
        money = Math.addExact(money, amount);
    }

    /**
     * Resets the player's money to zero.
     */
    public void resetBalanceToZero() {
        money = 0;
    }

    // endregion

    // region Cards

    /**
     * Returns the card of the given type that the player holds.
     *
     * @param cardType the type of card to look for; must not be {@code null}
     * @return the card of the given type
     * @throws IllegalStateException if the player does not hold a card of the given type
     */
    public Card getCard(CardType cardType) {
        Objects.requireNonNull(cardType, "cardType must not be null");
        return cards.stream()
                .filter(card -> card.type() == cardType)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(name + " does not have a " + cardType + " card"));
    }

    /**
     * Returns the action cards the player currently holds.
     * <p>
     * A card type appears once per held card.
     *
     * @return an unmodifiable copy of the player's cards
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    /**
     * Gives the player a card.
     * <p>
     * The hand limit is not checked here; it is handled in the discard phase.
     *
     * @param card card to add; must not be {@code null}
     */
    public void addCard(Card card) {
        cards.add(Objects.requireNonNull(card, "card must not be null"));
    }

    /**
     * Clears all cards from the player's hand.
     */
    public void clearCards() {
        cards.clear();
    }

    /**
     * Removes a card from the player's hand.
     * <p>
     * Throws an exception if the player does not hold such a card.
     *
     * @param card card to remove; must not be {@code null}
     * @throws IllegalStateException if the player does not hold such a card
     */
    public void removeCard(Card card) {
        Objects.requireNonNull(card, "card must not be null");
        if (!cards.remove(card)) {
            throw new IllegalStateException(name + " does not have card " + card);
        }
    }

    /**
     * Removes a card of the given type from the player's hand.
     *
     * @param cardType the type of card to remove; must not be {@code null}
     * @throws IllegalStateException if the player does not hold a card of this type
     * @see #getCard(CardType)
     * @see #removeCard(Card)
     */
    public void removeCard(CardType cardType) {
        Card card = getCard(cardType);
        removeCard(card);
    }

    // endregion

    // region Pieces

    /**
     * Returns a piece of the player that stands on the given tile, if any.
     *
     * @param tile tile to look at; must not be {@code null}
     * @return the piece on the tile, or an empty Optional if none of the player's pieces is there
     */
    public Optional<Piece> getPiece(Tile tile) {
        Objects.requireNonNull(tile, "tile must not be null");
        return pieces.stream()
                .filter(piece -> piece.getCurrentTile().equals(tile))
                .findFirst();
    }

    /**
     * Returns all the player's pieces that stand on the given tile.
     *
     * @param tile tile to look at; must not be {@code null}
     * @return an unmodifiable list of the player's pieces on the tile, empty if none of them is there
     */
    public List<Piece> getPieces(Tile tile) {
        Objects.requireNonNull(tile, "tile must not be null");
        return pieces.stream()
                .filter(piece -> piece.getCurrentTile().equals(tile))
                .toList();
    }

    /**
     * Returns all pieces of the player.
     *
     * @return an unmodifiable copy of the player's pieces
     */
    public List<Piece> getPieces() {
        return List.copyOf(pieces);
    }

    // endregion
}
