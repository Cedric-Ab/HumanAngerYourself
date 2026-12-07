package ch.zhaw.it.pm.humanangeryourself.domain.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyProperty;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.CardOffer;
import ch.zhaw.it.pm.humanangeryourself.config.BankruptcyConfig;
import ch.zhaw.it.pm.humanangeryourself.config.CardConfig;
import ch.zhaw.it.pm.humanangeryourself.config.GamblingConfig;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.config.PropertySizeConfiguration;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Npc;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Property;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;
import ch.zhaw.it.pm.humanangeryourself.domain.model.TileType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings({"unused", "UnusedReturnValue"})
class EconomyTest {
    private GameConfig config;
    private Economy economy;
    private Board board;
    private Player player;
    private Player otherPlayer;

    @BeforeEach
    void setUp() {
        config = new GameConfig(1_000, 100, 2,
                GamblingConfig.defaults(), CardConfig.defaults(), BankruptcyConfig.defaults(),
                Map.of(
                        PropertySize.SMALL, new PropertySizeConfiguration(100, 10),
                        PropertySize.MEDIUM, new PropertySizeConfiguration(200, 20),
                        PropertySize.LARGE, new PropertySizeConfiguration(500, 50)),
                List.of());
        economy = new Economy(config);
        board = new Board(Map.of());
        player = createPlayer(PlayerColor.RED, 1_000);
        otherPlayer = createPlayer(PlayerColor.BLUE, 750);
    }

    private Player createPlayer(PlayerColor color, long money) {
        List<Tile> homeTiles = board.getHomeTiles(color);
        List<Piece> pieces = IntStream.range(0, homeTiles.size())
                .mapToObj(index -> new Piece(homeTiles.get(index)))
                .toList();
        return new Player(color.name(), color, money, pieces);
    }

    private Tile getTileById(int id) {
        return board.getTileById(id);
    }

    private long getMoney(Player p) {
        return p.getMoney();
    }

    private long getMoney() {
        return getMoney(player);
    }

    private void setMoney(long money) {
        setMoney(player, money);
    }

    private void setMoney(Player p, long money) {
        p.resetBalanceToZero();
        p.changeBalanceBy(money);
    }

    private Piece getPiece(Player p, int index) {
        return p.getPieces().get(index);
    }

    private Piece getPiece(int index) {
        return getPiece(player, index);
    }

    private List<Card> getCards(Player p) {
        return p.getCards();
    }

    private List<Card> getCards() {
        return getCards(player);
    }

    private Tile movePiece(Player p, int index, Tile tile) {
        getPiece(p, index).moveTo(tile);
        return tile;
    }

    private Tile movePiece(int index, Tile tile) {
        return movePiece(player, index, tile);
    }

    private Tile movePiece(Player p, int index, int tileId) {
        return movePiece(p, index, getTileById(tileId));
    }

    private Tile movePiece(int index, int tileId) {
        return movePiece(player, index, tileId);
    }

    @Nested
    class CardOffersTest {
        private void visitNpcs() {
            setMoney(100);
            Tile firstNpcTile = new Tile(1, TileType.SAFE, 0, new Npc("First", List.of(
                    new CardOffer(CardType.TRY_AGAIN, 40),
                    new CardOffer(CardType.SPEED_BOOST, 100),
                    new CardOffer(CardType.SWITCH, 101))));
            Tile secondNpcTile = new Tile(16, TileType.SAFE, 1,
                    new Npc("Second", List.of(new CardOffer(CardType.MONEY_TIGER, 75))));
            movePiece(0, firstNpcTile);
            movePiece(1, secondNpcTile);
            movePiece(2, 2);
        }

        @Test
        void cardOffersMatchBudget() {
            visitNpcs();

            List<BuyCard> offers = economy.getBuyableCards(player);

            assertEquals(3, offers.size());

            assertTrue(offers.contains(new BuyCard(1, CardType.TRY_AGAIN)));
            assertTrue(offers.contains(new BuyCard(1, CardType.SPEED_BOOST)));
            assertFalse(offers.contains(new BuyCard(1, CardType.SWITCH)));
        }

        @Test
        void cardOffersIncludeEachSeller() {
            visitNpcs();

            List<BuyCard> offers = economy.getBuyableCards(player);

            assertTrue(offers.contains(new BuyCard(1, CardType.TRY_AGAIN)));
            assertTrue(offers.contains(new BuyCard(16, CardType.MONEY_TIGER)));
        }

        @Test
        void cardOffersKeepBalance() {
            visitNpcs();

            economy.getBuyableCards(player);

            assertEquals(100, getMoney());
        }

        @Test
        void cardOffersKeepHand() {
            visitNpcs();

            economy.getBuyableCards(player);

            assertTrue(getCards().isEmpty());
        }

        @ParameterizedTest
        @ValueSource(longs = {-1, 0, 99})
        void cardOffersRequireFunds(long balance) {
            setMoney(balance);
            Tile npcTile = new Tile(1, TileType.SAFE, 0,
                    new Npc("Seller", List.of(new CardOffer(CardType.TRY_AGAIN, 100))));
            movePiece(1, npcTile);

            assertTrue(economy.getBuyableCards(player).isEmpty());
        }

        @Test
        void cardOffersRequireSeller() {
            assertTrue(economy.getBuyableCards(player).isEmpty());
        }

        @Test
        void cardOffersRequirePieces() {
            Player playerWithoutPieces = new Player("No pieces", PlayerColor.RED, 1_000, List.of());

            assertTrue(economy.getBuyableCards(playerWithoutPieces).isEmpty());
        }

        @Test
        void noDuplicateCardOffers() {
            Tile npcTile = new Tile(1, TileType.SAFE, 0, new Npc("Jimmy", List.of(
                    new CardOffer(CardType.SPEED_BOOST, 100))));
            movePiece(0, npcTile);
            movePiece(1, npcTile);

            assertEquals(1, economy.getBuyableCards(player).size());
        }
    }

    @Nested
    class BuyPropertyTest {
        @ParameterizedTest
        @CsvSource({"SMALL, 100", "MEDIUM, 200", "LARGE, 500"})
        void buyPropertyChargesPrice(PropertySize size, long price) {
            Tile tile = getTileById(1);

            economy.buyProperty(player, tile, size);

            assertEquals(1_000 - price, getMoney());
        }

        @ParameterizedTest
        @EnumSource(PropertySize.class)
        void buyPropertyAssignsOwner(PropertySize size) {
            Tile tile = getTileById(1);

            economy.buyProperty(player, tile, size);

            assertSame(player, tile.getProperty().orElseThrow().getOwner());
        }

        @ParameterizedTest
        @EnumSource(PropertySize.class)
        void buyPropertySetsSize(PropertySize size) {
            Tile tile = getTileById(1);

            economy.buyProperty(player, tile, size);

            assertEquals(size, tile.getProperty().orElseThrow().getSize());
        }
    }

    @Nested
    class PropertyOffersTest {
        private static Stream<Arguments> propertyBudgets() {
            return Stream.of(
                    Arguments.of(-1L, List.of()),
                    Arguments.of(99L, List.of()),
                    Arguments.of(100L, List.of(PropertySize.SMALL)),
                    Arguments.of(199L, List.of(PropertySize.SMALL)),
                    Arguments.of(200L, List.of(PropertySize.SMALL, PropertySize.MEDIUM)),
                    Arguments.of(499L, List.of(PropertySize.SMALL, PropertySize.MEDIUM)),
                    Arguments.of(500L, List.of(PropertySize.SMALL, PropertySize.MEDIUM, PropertySize.LARGE))
            );
        }

        private Tile visitPropertyTile(long balance) {
            setMoney(balance);
            return movePiece(0, 1);
        }

        private void visitPropertyTiles() {
            setMoney(200);
            movePiece(0, 1);
            movePiece(1, 16);
            movePiece(2, 5);
            movePiece(3, 2)
                    .setProperty(new Property(otherPlayer, PropertySize.SMALL));
        }

        private void visitQuarters(int propertyCount) {
            getTileById(2).setProperty(new Property(player, PropertySize.SMALL));
            for (int i = 1; i < propertyCount; i++) {
                getTileById(2 + i).setProperty(new Property(otherPlayer, PropertySize.SMALL));
            }
            movePiece(0, 1);
            movePiece(1, 16);
        }

        @ParameterizedTest
        @MethodSource("propertyBudgets")
        void propertyOffersMatchBudget(long balance, List<PropertySize> affordableSizes) {
            Tile tile = visitPropertyTile(balance);
            Set<BuyProperty> expected = affordableSizes.stream()
                    .map(size -> new BuyProperty(tile.getId(), size))
                    .collect(Collectors.toSet());

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertEquals(expected.size(), offers.size());
            assertEquals(expected, Set.copyOf(offers));
        }

        @ParameterizedTest
        @ValueSource(longs = {-1, 99, 100, 199, 200, 499, 500})
        void propertyOffersKeepBalance(long balance) {
            visitPropertyTile(balance);

            economy.getBuyableProperties(player, board);

            assertEquals(balance, getMoney());
        }

        @ParameterizedTest
        @ValueSource(longs = {-1, 99, 100, 199, 200, 499, 500})
        void propertyOffersKeepTileEmpty(long balance) {
            Tile tile = visitPropertyTile(balance);

            economy.getBuyableProperties(player, board);

            assertTrue(tile.getProperty().isEmpty());
        }

        @Test
        void propertyOffersCombineTiles() {
            visitPropertyTiles();

            List<BuyProperty> offers = economy.getBuyableProperties(player, board).stream()
                    .filter(offer -> offer.tile() == 1 || offer.tile() == 16)
                    .toList();

            assertEquals(4, offers.size());
            assertEquals(Set.of(
                    new BuyProperty(1, PropertySize.SMALL),
                    new BuyProperty(1, PropertySize.MEDIUM),
                    new BuyProperty(16, PropertySize.SMALL),
                    new BuyProperty(16, PropertySize.MEDIUM)), Set.copyOf(offers));
        }

        @Test
        void propertyOffersSkipSafeTiles() {
            visitPropertyTiles();

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertTrue(offers.stream().noneMatch(offer -> offer.tile() == 5));
        }

        @Test
        void propertyOffersSkipOccupiedTiles() {
            visitPropertyTiles();

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertTrue(offers.stream().noneMatch(offer -> offer.tile() == 2));
        }

        @Test
        void propertyOffersUseVisitedTiles() {
            visitPropertyTiles();
            Set<Integer> visited = Set.of(1, 2, 5, 16);

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertTrue(offers.stream().allMatch(offer -> visited.contains(offer.tile())));
        }

        @ParameterizedTest
        @ValueSource(ints = {2, 3})
        void propertyOffersSkipFullQuarters(int propertyCount) {
            visitQuarters(propertyCount);

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertTrue(offers.stream().noneMatch(offer -> offer.tile() == 1));
        }

        @ParameterizedTest
        @ValueSource(ints = {2, 3})
        void propertyOffersAllowOpenQuarters(int propertyCount) {
            visitQuarters(propertyCount);

            List<BuyProperty> offers = economy.getBuyableProperties(player, board).stream()
                    .filter(offer -> offer.tile() == 16)
                    .toList();

            assertEquals(3, offers.size());
            assertEquals(Set.of(
                    new BuyProperty(16, PropertySize.SMALL),
                    new BuyProperty(16, PropertySize.MEDIUM),
                    new BuyProperty(16, PropertySize.LARGE)), Set.copyOf(offers));
        }

        @ParameterizedTest
        @ValueSource(ints = {2, 3})
        void propertyOffersUseVisitedTracks(int propertyCount) {
            visitQuarters(propertyCount);

            List<BuyProperty> offers = economy.getBuyableProperties(player, board);

            assertTrue(offers.stream().allMatch(offer -> offer.tile() == 1 || offer.tile() == 16));
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 4})
        void propertyOffersRejectInvalidQuarter(int quarter) {
            assertThrows(IllegalArgumentException.class, () -> {
                Tile tile = new Tile(999, TileType.TRACK, quarter, null);
                movePiece(0, tile);
                economy.getBuyableProperties(player, board);
            });
        }

        @Test
        void propertyOffersRequirePieces() {
            Player playerWithoutPieces = new Player("No pieces", PlayerColor.RED, 1_000, List.of());

            assertTrue(economy.getBuyableProperties(playerWithoutPieces, board).isEmpty());
        }

        @Test
        void noDuplicatePropertyOffers() {
            setMoney(100);
            movePiece(0, 1);
            movePiece(1, 1);
            assertEquals(1, economy.getBuyableProperties(player, board).size());
        }
    }

    @Nested
    class BuyCardTest {
        private Tile npcTile;

        @BeforeEach
        public void setUp() {
            CardOffer offer = new CardOffer(CardType.TRY_AGAIN, 125);
            Npc npc = new Npc("Seller", List.of(offer));
            npcTile = new Tile(5, TileType.SAFE, 0, npc);

            movePiece(0, npcTile);
        }

        @Test
        void buyCardChargesPrice() {
            economy.buyCard(player, npcTile, CardType.TRY_AGAIN);

            assertEquals(875, getMoney());
        }

        @Test
        void buyCardAddsToHand() {
            player.addCard(Card.fromType(CardType.SWITCH));

            economy.buyCard(player, npcTile, CardType.TRY_AGAIN);

            List<CardType> expected = List.of(CardType.SWITCH, CardType.TRY_AGAIN);
            assertEquals(expected, getCards().stream().map(Card::type).toList());
        }
    }

    @Nested
    class CollectRent {
        @ParameterizedTest
        @CsvSource({"SMALL, 10", "MEDIUM, 20", "LARGE, 50"})
        void collectRentDebitsPayer(PropertySize size, long rent) {
            Tile tile = getTileById(1);
            tile.setProperty(new Property(otherPlayer, size));

            economy.collectRent(player, tile);

            assertEquals(1_000 - rent, getMoney());
        }

        @ParameterizedTest
        @CsvSource({"SMALL, 10", "MEDIUM, 20", "LARGE, 50"})
        void collectRentCreditsOwner(PropertySize size, long rent) {
            Tile tile = getTileById(1);
            tile.setProperty(new Property(otherPlayer, size));

            economy.collectRent(player, tile);

            assertEquals(750 + rent, getMoney(otherPlayer));
        }

        @Test
        void unownedTileDoesNotChargeRent() {
            economy.collectRent(player, getTileById(1));

            assertEquals(1_000, getMoney());
        }

        @Test
        void ownPropertyDoesNotChargeRent() {
            Tile tile = getTileById(1);
            tile.setProperty(new Property(player, PropertySize.MEDIUM));

            economy.collectRent(player, tile);

            assertEquals(1_000, getMoney());
        }
    }

    @Nested
    class DeptLimit {
        @ParameterizedTest
        @CsvSource({
                "-101, true", "-100, false", "-99, false", "-1, false",
                "0, false", "1, false", "99, false", "100, false", "101, false"
        })
        void debtLimitUsesThreshold(long balance, boolean expected) {
            setMoney(balance);

            assertEquals(expected, economy.isOverDebtLimit(player));
        }

        @ParameterizedTest
        @CsvSource({"-1, true", "0, false", "1, false"})
        void zeroDebtLimitUsesThreshold(long balance, boolean expected) {
            GameConfig noDebt = config.withDebtLimit(0);
            economy = new Economy(noDebt);
            setMoney(balance);

            assertEquals(expected, economy.isOverDebtLimit(player));
        }
    }

    @Nested
    class Bankrupt {
        private void configureBankruptcy(BankruptcyConfig bankruptcy) {
            economy = new Economy(config.withBankruptcyConfig(bankruptcy));
        }

        @BeforeEach
        void setUp() {
            configureBankruptcy(new BankruptcyConfig(Optional.empty(), true, true, 3, Set.of(TileType.SAFE)));
            getTileById(1).setProperty(new Property(player, PropertySize.SMALL));
            getTileById(16).setProperty(new Property(player, PropertySize.LARGE));
            getTileById(2).setProperty(new Property(otherPlayer, PropertySize.MEDIUM));
            movePiece(0, 1);
            movePiece(1, 16);
            movePiece(2, 31);
            movePiece(3, 5);
            movePiece(otherPlayer, 0, 21);
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptSendsPiecesHome(long balance) {
            setMoney(balance);

            economy.bankrupt(board, player);

            player.getPieces().stream().limit(3)
                    .forEach(piece -> assertSame(piece.getHomeTile(), piece.getCurrentTile()));
            assertSame(getTileById(5), getPiece(3).getCurrentTile());
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptResetsBalance(long balance) {
            setMoney(balance);

            economy.bankrupt(board, player);

            assertEquals(1_000, getMoney());
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptRemovesProperties(long balance) {
            setMoney(balance);

            economy.bankrupt(board, player);

            assertTrue(getTileById(1).getProperty().isEmpty());
            assertTrue(getTileById(16).getProperty().isEmpty());
            assertTrue(board.getPropertiesOfPlayer(player).isEmpty());
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptKeepsOtherPiece(long balance) {
            setMoney(balance);
            Piece otherPiece = getPiece(otherPlayer, 0);
            Tile otherPosition = getTileById(21);

            economy.bankrupt(board, player);

            assertSame(otherPosition, otherPiece.getCurrentTile());
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptKeepsOtherBalance(long balance) {
            setMoney(balance);

            economy.bankrupt(board, player);

            assertEquals(750, getMoney(otherPlayer));
        }

        @ParameterizedTest
        @ValueSource(longs = {-300, 0, 500})
        void bankruptKeepsOtherProperty(long balance) {
            setMoney(balance);
            Tile otherPropertyTile = getTileById(2);
            Property otherProperty = otherPropertyTile.getProperty().orElseThrow();

            economy.bankrupt(board, player);

            assertSame(otherProperty, otherPropertyTile.getProperty().orElseThrow());
        }

        @Test
        void bankruptUsesConfiguredBalance() {
            configureBankruptcy(new BankruptcyConfig(Optional.of(250L), true, true, 0, Set.of()));
            setMoney(-300);

            economy.bankrupt(board, player);

            assertEquals(250, getMoney());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void bankruptClearsCardsOnlyWhenConfigured(boolean clearCards) {
            configureBankruptcy(new BankruptcyConfig(Optional.empty(), clearCards, true, 0, Set.of()));
            Card card = Card.fromType(CardType.TRY_AGAIN);
            Card otherCard = Card.fromType(CardType.SWITCH);
            player.addCard(card);
            otherPlayer.addCard(otherCard);

            economy.bankrupt(board, player);

            assertEquals(clearCards ? List.of() : List.of(card), getCards());
            assertEquals(List.of(otherCard), getCards(otherPlayer));
        }

        @Test
        void bankruptKeepsPropertiesWhenConfigured() {
            configureBankruptcy(new BankruptcyConfig(Optional.empty(), true, false, 0, Set.of()));
            Property first = getTileById(1).getProperty().orElseThrow();
            Property second = getTileById(16).getProperty().orElseThrow();

            economy.bankrupt(board, player);

            assertSame(first, getTileById(1).getProperty().orElseThrow());
            assertSame(second, getTileById(16).getProperty().orElseThrow());
        }

        @ParameterizedTest
        @CsvSource({"0, 0", "1, 1", "2, 2", "3, 3", "4, 4", "10, 4"})
        void bankruptResetsAtMostConfiguredNumberOfPieces(int limit, int expected) {
            configureBankruptcy(new BankruptcyConfig(Optional.empty(), true, true, limit, Set.of()));

            economy.bankrupt(board, player);

            assertEquals(expected, player.getPieces().stream()
                    .filter(piece -> piece.getCurrentTile() == piece.getHomeTile()).count());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void bankruptRespectsExcludedTileTypes(boolean excludeSafe) {
            configureBankruptcy(new BankruptcyConfig(Optional.empty(), true, true, 4,
                    excludeSafe ? Set.of(TileType.SAFE) : Set.of()));

            economy.bankrupt(board, player);

            assertSame(getPiece(0).getHomeTile(), getPiece(0).getCurrentTile());
            assertSame(getPiece(1).getHomeTile(), getPiece(1).getCurrentTile());
            assertSame(getPiece(2).getHomeTile(), getPiece(2).getCurrentTile());
            assertSame(excludeSafe ? getTileById(5) : getPiece(3).getHomeTile(), getPiece(3).getCurrentTile());
        }
    }
}
