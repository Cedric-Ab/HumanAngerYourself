package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyProperty;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.CardOffer;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.config.PropertySizeConfiguration;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Property;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;
import ch.zhaw.it.pm.humanangeryourself.domain.model.TileType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Game logic for everything related to money: buying properties and cards,
 * collecting rent, checking debt limits and handling bankruptcy.
 */
public class Economy {
    private final GameConfig config;

    /**
     * Creates a new economy logic instance with the given configuration.
     *
     * @param config the configuration to use; must not be {@code null}
     */
    public Economy(GameConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    // region Debt & Bankruptcy

    /**
     * Returns whether the player's debt exceeds the allowed limit.
     *
     * @param player the player to check; must not be {@code null}
     * @return {@code true} if the player is over the debt limit and has to go bankrupt
     */
    public boolean isOverDebtLimit(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return player.getMoney() < -config.debtLimit();
    }

    /**
     * Declares the given player bankrupt and updates the board accordingly.
     * <p>
     * Applies the configured bankruptcy settings:
     * <ul>
     *     <li>sends up to the configured number of eligible pieces home, excluding those on exempt tile types</li>
     *     <li>resets the player's balance to the configured amount or the starting balance</li>
     *     <li>removes the player's properties if property clearing is enabled</li>
     *     <li>removes the player's cards if card clearing is enabled</li>
     * </ul>
     *
     * @param board  the board the player is playing on; must not be {@code null}
     * @param player the player who goes bankrupt; must not be {@code null}
     */
    public void bankrupt(Board board, Player player) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(player, "player must not be null");
        sendPlayersPiecesBackHome(player);

        resetBalance(player);

        if (config.bankruptcy().clearCards()) {
            player.clearCards();
        }
        if (config.bankruptcy().clearProperties()) {
            removePlayersProperties(player, board);
        }
    }

    private void sendPlayersPiecesBackHome(Player player) {
        List<Piece> piecesToSendBackHome = new ArrayList<>(
                player.getPieces().stream()
                        .filter(piece -> piece.getCurrentTile().getType() != TileType.HOME)
                        .filter(piece -> config.bankruptcy().isTileTypeResettable(piece.getCurrentTile().getType()))
                        .toList()
        );
        for (int i = 0; i < config.bankruptcy().numPiecesToSendBackHome() && !piecesToSendBackHome.isEmpty(); i++) {
            int index = new Random().nextInt(piecesToSendBackHome.size());
            piecesToSendBackHome.get(index).sendHome();
            piecesToSendBackHome.remove(index);
        }
    }

    private void resetBalance(Player player) {
        player.resetBalanceToZero();
        player.changeBalanceBy(config.bankruptcy().getResetMoneyToOrDefault(config.startMoney()));
    }

    private void removePlayersProperties(Player player, Board board) {
        board.getTiles().stream()
                .filter(tile -> tile.getProperty().isPresent())
                .filter(tile -> tile.getProperty().get().getOwner().equals(player))
                .forEach(Tile::removeProperty);
    }

    // endregion

    // region Properties

    /**
     * Returns all property purchases the given player can currently make.
     *
     * @param player the player who wants to buy properties; must not be {@code null}
     * @param board  the board; must not be {@code null}
     * @return the possible {@link BuyProperty} actions, empty if none are available
     */
    public List<BuyProperty> getBuyableProperties(Player player, Board board) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(board, "board must not be null");
        long budget = player.getMoney();
        Map<PropertySize, PropertySizeConfiguration> propertyPrices = config.propertyPrices();

        if (budget < propertyPrices.get(PropertySize.SMALL).price()) {
            // the player can afford nothing
            return List.of();
        }

        // tiles where the player can buy properties
        // (cannot be a Stream, because it is consumed multiple times when creating the Cartesian product below)
        List<Tile> availableTiles = findPlayersPositions(player)
                .filter(tile -> isTileBuyable(tile, board))
                .toList();

        // property sizes the player can afford
        Stream<PropertySize> availableSizes = propertyPrices.entrySet().stream()
                .filter(entry -> entry.getValue().price() <= budget)
                .map(Map.Entry::getKey);

        // find the Cartesian product of available tiles and available sizes, then map to actions
        return availableSizes.flatMap(entry -> availableTiles.stream()
                        .map(tile -> new BuyProperty(tile.getId(), entry)))
                .toList();
    }

    /**
     * Checks whether a property could be placed on a given tile right now.
     *
     * @param tile  the tile to check for availability
     * @param board the board
     * @return true if the tile is buyable, false otherwise
     */
    private boolean isTileBuyable(Tile tile, Board board) {
        return !tile.isSafe() && tile.getProperty().isEmpty() && !isQuarterFull(tile.getQuarter(), board);
    }

    /**
     * Executes the purchase of a property.
     * <p>
     * Does not check whether the player can afford the purchase or whether the tile meets purchase rules beyond
     * rejecting an existing property.
     *
     * @param player the player who wants to buy; must not be {@code null}
     * @param tile   the tile the property is on; must not be {@code null}
     * @param size   the size of the property to buy; must not be {@code null}
     * @throws IllegalStateException if the tile already has a property
     */
    public void buyProperty(Player player, Tile tile, PropertySize size) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(tile, "tile must not be null");
        Objects.requireNonNull(size, "size must not be null");
        player.changeBalanceBy(-config.propertyPrices().get(size).price());
        tile.setProperty(new Property(player, size));
    }

    /**
     * Checks whether a given quarter already has the maximum number of properties.
     *
     * @param quarter the quarter to check
     * @param board   the board
     * @return true if the quarter can have no more properties, false otherwise
     * @throws IllegalArgumentException if the quarter is not in the range 0-4
     */
    private boolean isQuarterFull(int quarter, Board board) {
        if (quarter < 0 || quarter >= 4) {
            throw new IllegalArgumentException("Invalid quarter: " + quarter);
        }
        Objects.requireNonNull(board);

        return board.getTilesOfQuarter(quarter).stream()
                .filter(t -> t.getProperty().isPresent())
                .count() >= config.maxPropertiesPerQuarter();
    }

    /**
     * Finds all tiles a given player's pieces are currently on.
     *
     * @param player the player
     * @return a stream of tiles
     */
    private Stream<Tile> findPlayersPositions(Player player) {
        return player.getPieces()
                .stream()
                .map(Piece::getCurrentTile)
                .distinct();
    }

    /**
     * Pays all rent for the given player, i.e. for all pieces of the player that are currently on a property.
     *
     * @param debtor the player who has to pay rent; must not be {@code null}
     */
    public void payAllRent(Player debtor) {
        Objects.requireNonNull(debtor, "debtor must not be null");
        debtor.getPieces().stream()
                .map(Piece::getCurrentTile)
                .forEach(tile -> collectRent(debtor, tile));
    }

    /**
     * Collects rent from a player who landed on a property owned by another player.
     * <p>
     * If there is no property on the tile, this function does nothing and returns without throwing.
     *
     * @param debtor the player who moved their piece; must not be {@code null}
     * @param tile   the tile the player landed on; must not be {@code null}
     */
    void collectRent(Player debtor, Tile tile) {
        Objects.requireNonNull(debtor, "debtor must not be null");
        Objects.requireNonNull(tile, "tile must not be null");
        if (tile.getProperty().isEmpty()) {
            return;
        }

        Property property = tile.getProperty().get();
        long rent = property.getRent(config);
        Player owner = property.getOwner();

        if (owner == debtor) {
            return;
        }

        debtor.changeBalanceBy(-rent);
        owner.changeBalanceBy(rent);
    }

    // endregion

    // region NPCs

    /**
     * Returns all cards the given player can buy from NPCs right now.
     * <p>
     * A card can be bought if an NPC that sells it stands on the same tile as one of the player's pieces,
     * the player is not in debt and the player can pay the price.
     * Whether the player has already bought a card in this turn is not checked here.
     * </p>
     *
     * @param player the player who wants to buy cards; must not be {@code null}
     * @return the possible {@link BuyCard} actions, empty if none are available
     */
    public List<BuyCard> getBuyableCards(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return player.getPieces().stream()
                .map(Piece::getCurrentTile)
                .distinct()
                .flatMap(tile -> tile.getNpc().stream()
                        .flatMap(npc -> npc.offers().stream())
                        .filter(offer -> canBuyCard(player, offer))
                        .map(offer -> new BuyCard(tile.getId(), offer.cardType())))
                .toList();
    }

    /**
     * Finds the offer for the given card at the NPC on the given tile if the player may buy it.
     *
     * @param player   the player who wants to buy the card
     * @param npcTile  the tile the NPC stands on
     * @param cardType the type of card to buy
     * @return the offer, or an empty Optional if the player may not buy the card there
     */
    private Optional<CardOffer> findBuyableOffer(Player player, Tile npcTile, CardType cardType) {
        if (player.getPiece(npcTile).isEmpty()) {
            return Optional.empty();
        }
        return npcTile.getNpc()
                .flatMap(npc -> npc.findOffer(cardType))
                .filter(offer -> canBuyCard(player, offer));
    }

    /**
     * Returns whether the player's money allows buying the offered card.
     * Players in debt cannot buy anything and a purchase must not lead into debt.
     *
     * @param player the player who wants to buy
     * @param offer  the offered card with its price
     * @return {@code true} if the player can pay for the card
     */
    private boolean canBuyCard(Player player, CardOffer offer) {
        return !player.isInDebt() && player.getMoney() >= offer.price();
    }

    /**
     * Buys a card from the NPC on the given tile, deducting its price and adding it to the player's hand.
     *
     * @param player   the player who buys the card; must not be {@code null}
     * @param npcTile  the tile the selling NPC stands on; must not be {@code null}
     * @param cardType the type of card to buy; must not be {@code null}
     * @throws InvalidActionException if the player cannot buy the card from the NPC on the tile
     */
    public void buyCard(Player player, Tile npcTile, CardType cardType) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(npcTile, "npcTile must not be null");
        Objects.requireNonNull(cardType, "cardType must not be null");
        CardOffer offer = findBuyableOffer(player, npcTile, cardType)
                .orElseThrow(() -> new InvalidActionException(player, new BuyCard(npcTile.getId(), cardType),
                        player + " cannot buy " + cardType + " from the NPC on tile " + npcTile.getId()));
        player.changeBalanceBy(-offer.price());
        player.addCard(Card.fromType(cardType));
    }

    // endregion
}
