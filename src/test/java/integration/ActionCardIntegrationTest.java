package integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.PlayCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.api.action.TargetPiece;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.CardResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.MoneyResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.card.Card;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.MoneyTigerCard;
import ch.zhaw.it.pm.humanangeryourself.domain.card.types.TryAgainCard;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Piece;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ActionCard Integration Test")
public class ActionCardIntegrationTest extends BaseIntegrationTest {
    private void rushThroughRound() {
        rushThroughTurn();
        rushThroughTurn();
        rushThroughTurn();
        rushThroughTurn();
    }

    private void giveCurrentPlayerCard(CardType cardType) {
        getCurrentPlayer().addCard(Card.fromType(cardType));

        // so that the available actions are recalculated
        rushThroughRound();
    }

    private void playCard(CardType cardType) {
        submitChecked(new PlayCard(cardType));
    }

    @Nested
    @DisplayName("General Card Rules")
    class GeneralCardRules {
        @Test
        @DisplayName("Cards may only be played during step one")
        void cardsMayOnlyBePlayedDuringStepOne() {
            // Arrange
            getCurrentPlayer().resetBalanceToZero();
            getCurrentPlayer().changeBalanceBy(-1000);
            giveCurrentPlayerCard(CardType.DOUBLE_IT);

            // Assert
            assertTrue(availableActions().stream().anyMatch(PlayCard.class::isInstance),
                    "Expected PlayCard actions to be available during step 1");

            // Act
            rushThroughPrimaryAction();

            // Assert
            assertFalse(availableActions().stream().anyMatch(PlayCard.class::isInstance),
                    "Expected PlayCard actions to be unavailable outside of step 1");
        }

        @Test
        @DisplayName("Player may play only one card per turn")
        void playerMayPlayOnlyOneCardPerTurn() {
            // Arrange
            giveCurrentPlayerCard(CardType.SPEED_BOOST);
            giveCurrentPlayerCard(CardType.SPEED_BOOST);

            // Act
            submitChecked(availableActions().stream()
                    .filter(PlayCard.class::isInstance)
                    .map(PlayCard.class::cast)
                    .findFirst()
                    .orElseThrow());

            // Assert
            assertFalse(availableActions().stream().anyMatch(PlayCard.class::isInstance),
                    "Expected no further PlayCard actions after a card was played this turn");
        }
    }

    @Nested
    @DisplayName("Hand Cards")
    class HandCards {
        @Test
        @DisplayName("Try Again guarantees gambling card result")
        void tryAgain() {
            giveCurrentPlayerCard(CardType.TRY_AGAIN);

            setGambleResult(CardType.DOUBLE_IT, TryAgainCard.class);
            playCard(CardType.TRY_AGAIN);

            assertInstanceOf(CardResult.class,
                    getSnapshot().primaryActionResult(),
                    "Expected Try Again to guarantee a gambling card result");
            assertEquals(CardType.DOUBLE_IT,
                    ((CardResult) getSnapshot().primaryActionResult()).cardType(),
                    "Expected Try Again to guarantee a gambling card result of Double It " +
                            "(the value set by the test rig)");

            assertFalse(getSnapshot().viewerCards().contains(CardType.TRY_AGAIN),
                    "Expected Try Again card to be consumed after use");
        }

        @Nested
        @DisplayName("Speed Boost")
        class SpeedBoost {
            @Test
            @DisplayName("Speed Boost doubles next movement")
            void speedBoost() {
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(5);

                playCard(CardType.SPEED_BOOST);

                assertEquals(new RollResult(5, 10), getSnapshot().primaryActionResult(),
                        "Expected Speed Boost to double the die roll");
            }

            @ParameterizedTest
            @ValueSource(ints = {5, 6})
            @DisplayName("Get out of home with Speed Boost")
            void getOutOfHomeWithSpeedBoost(int roll) {
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(roll);

                playCard(CardType.SPEED_BOOST);

                assertEquals(new RollResult(roll, roll * 2), getSnapshot().primaryActionResult(),
                        "Expected Speed Boost to double the die roll");
                assertFalse(getMoveActions().isEmpty(),
                        "Expected Speed Boost to allow moving out of home with a die roll of %d*2 (=%d)"
                                .formatted(roll, roll * 2));
            }

            @ParameterizedTest
            @ValueSource(ints = {1, 2, 3, 4})
            @DisplayName("Cannot get out of home with Speed Boost")
            void cannotGetOutOfHomeWithSpeedBoost(int roll) {
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(roll);

                playCard(CardType.SPEED_BOOST);

                assertEquals(new RollResult(roll, roll * 2), getSnapshot().primaryActionResult(),
                        "Expected Speed Boost to double the die roll");
                assertTrue(getMoveActions().isEmpty(),
                        "Expected Speed Boost to not allow moving out of home with a die roll of %d*2 (=%d)"
                                .formatted(roll, roll * 2));
            }

            @Test
            @DisplayName("Roll again with Speed Boost with Roll 6")
            void rollAgainWithSpeedBoost6() {
                setPieceOntoTile(getFirstPiece(), 3);
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(6);

                playCard(CardType.SPEED_BOOST);

                submitChecked(getMoveActions().getFirst());

                assertEquals(6, ((RollResult) getSnapshot().primaryActionResult()).dieRoll(),
                        "Expected Speed Boost to result in a die roll of 6 (the value set by the test rig)");
                assertTrue(availableActions().contains(new Roll()),
                        "Expected Speed Boost to allow rolling again with a die roll of 6");
            }

            @ParameterizedTest
            @ValueSource(ints = {1, 2, 3, 4, 5})
            @DisplayName("No Roll again with Speed Boost with non 6 Roll")
            void noRollAgainWithSpeedBoost3(int roll) {
                setPieceOntoTile(getFirstPiece(), 3);
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(roll);

                playCard(CardType.SPEED_BOOST);

                submitChecked(getMoveActions().getFirst());

                assertEquals(roll, ((RollResult) getSnapshot().primaryActionResult()).dieRoll(),
                        "Expected Speed Boost to result in a die roll of %d (the value set by the test rig)"
                                .formatted(roll));
                assertFalse(availableActions().contains(new Roll()),
                        "Expected Speed Boost to not allow rolling again with a die roll of %d*2 (=%d)"
                                .formatted(roll, roll * 2));
            }

            @Test
            @DisplayName("Speed Boost is consumed after use")
            void isConsumedAfterUse() {
                giveCurrentPlayerCard(CardType.SPEED_BOOST);
                setRollDieResult(3);

                playCard(CardType.SPEED_BOOST);

                assertFalse(getSnapshot().viewerCards().contains(CardType.SPEED_BOOST),
                        "Expected Speed Boost card to be consumed after use");
            }
        }

        @Nested
        @DisplayName("Money Tiger")
        class MoneyTiger {
            @Test
            @DisplayName("Money Tiger guarantees gambling payout")
            void moneyTigerGuaranteesGamblingPayout() {
                giveCurrentPlayerCard(CardType.MONEY_TIGER);

                setGambleResult(1000, MoneyTigerCard.class);
                playCard(CardType.MONEY_TIGER);

                assertInstanceOf(MoneyResult.class,
                        getSnapshot().primaryActionResult(),
                        "Expected Money Tiger to guarantee a gambling payout");
            }

            @Test
            @DisplayName("Money Tiger doubles gambling payout")
            void moneyTigerDoublesGamblingPayout() {
                giveCurrentPlayerCard(CardType.MONEY_TIGER);

                setGambleResult(1000, MoneyTigerCard.class);
                playCard(CardType.MONEY_TIGER);

                long actualAmount = ((MoneyResult) getSnapshot().primaryActionResult()).amount();
                assertEquals(1000, actualAmount,
                        "Expected Money Tiger to double the gambling payout to 1000 (the value set by the test rig)");
            }

            @Test
            @DisplayName("Money Tiger is consumed after use")
            void moneyTigerIsConsumedAfterUse() {
                giveCurrentPlayerCard(CardType.MONEY_TIGER);

                setGambleResult(1000, MoneyTigerCard.class);
                playCard(CardType.MONEY_TIGER);

                assertFalse(getSnapshot().viewerCards().contains(CardType.MONEY_TIGER),
                        "Expected Money Tiger card to be consumed after use");
            }
        }

        @Nested
        @DisplayName("Double It")
        class DoubleIt {
            private static final int DEBT = 1000;
            private static final PlayerColor NEXT_PLAYER = PlayerColor.YELLOW;

            @BeforeEach
            void setup() {
                getCurrentPlayer().resetBalanceToZero();
                getCurrentPlayer().changeBalanceBy(-DEBT);

                giveCurrentPlayerCard(CardType.DOUBLE_IT);
            }

            @Test
            @DisplayName("Double It transfers double the debt to the next player")
            void doubleItTransfersDebtToNextPlayer() {
                long moneyBefore = getPlayerInfo(NEXT_PLAYER).money();

                giveCurrentPlayerCard(CardType.DOUBLE_IT);
                playCard(CardType.DOUBLE_IT);

                long moneyAfter = getPlayerInfo(NEXT_PLAYER).money();

                assertEquals(moneyBefore - DEBT * 2, moneyAfter,
                        "Expected Double It to transfer double the debt to the next player");
            }

            @Test
            @DisplayName("Double It sets player balance to zero")
            void doubleItSetsPlayerBalanceToZero() {
                giveCurrentPlayerCard(CardType.DOUBLE_IT);
                playCard(CardType.DOUBLE_IT);

                long balanceAfter = getDeciderInfo().money();

                assertEquals(0, balanceAfter,
                        "Expected Double It to set the player's balance to zero");
            }
        }

        @Nested
        @DisplayName("Switch")
        @SuppressWarnings("SameParameterValue")
        class Switch {
            private static final PlayerColor OTHER_PLAYER = PlayerColor.GREEN;

            private static final int TILE_ID_NORMAL_TILE_1 = 3;
            private static final int TILE_ID_NORMAL_TILE_2 = 8;
            private static final int TILE_ID_SAFE_TILE = 5;

            {
                if (getGame().getBoard().getTileById(TILE_ID_NORMAL_TILE_1).isSafe())
                    throw new IllegalStateException("TILE_ID_NORMAL_TILE_1 must be a normal tile");
                if (getGame().getBoard().getTileById(TILE_ID_NORMAL_TILE_2).isSafe())
                    throw new IllegalStateException("TILE_ID_NORMAL_TILE_2 must be a normal tile");
                if (!getGame().getBoard().getTileById(TILE_ID_SAFE_TILE).isSafe())
                    throw new IllegalStateException("TILE_ID_SAFE_TILE must be a safe tile");
            }

            private SwitchSetup setupSwitchSituation(int ownTile, int targetTile) {
                SwitchSetup setup = new SwitchSetup(getFirstPiece(),
                        getGame().getPlayer(OTHER_PLAYER).getPieces().getFirst());

                setup.ownPiece().moveTo(getGame().getBoard().getTileById(ownTile));
                setup.targetPiece().moveTo(getGame().getBoard().getTileById(targetTile));

                return setup;
            }

            @Test
            @DisplayName("Switch works on normal Tiles")
            void switchWorksOnNormalTiles() {
                SwitchSetup setup = setupSwitchSituation(TILE_ID_NORMAL_TILE_1, TILE_ID_NORMAL_TILE_2);

                giveCurrentPlayerCard(CardType.SWITCH);
                playCard(CardType.SWITCH);

                TargetPiece targetOwn = setup.targetOwn(decider());
                assertEquals(List.of(targetOwn), availableActions());
                assertTrue(availableActions().contains(targetOwn),
                        "Expected Switch action to be available for own piece on normal tile: " + availableActions());
                submitChecked(targetOwn);

                TargetPiece targetOther = setup.targetOther(OTHER_PLAYER);
                assertTrue(availableActions().contains(targetOther),
                        "Expected Switch action to be available for other player's piece on normal tile");
                submitChecked(targetOther);

                assertEquals(TILE_ID_NORMAL_TILE_2, setup.ownPiece().getCurrentTile().getId(),
                        "Expected own piece to be on the target piece's tile after switch");
                assertEquals(TILE_ID_NORMAL_TILE_1, setup.targetPiece().getCurrentTile().getId(),
                        "Expected target piece to be on the own piece's tile after switch");

                assertFalse(getSnapshot().viewerCards().contains(CardType.SWITCH),
                        "Expected Switch card to be consumed after use");
            }

            @Test
            @DisplayName("Switch does not work on Safe Tiles")
            void switchDoesNotWorkOnSafeTiles() {
                setupSwitchSituation(TILE_ID_NORMAL_TILE_1, TILE_ID_SAFE_TILE);

                giveCurrentPlayerCard(CardType.SWITCH);

                assertFalse(availableActions().contains(new PlayCard(CardType.SWITCH)),
                        "Expected Switch action to be unavailable not enough normal pieces to switch with " +
                                "(target piece is on a safe tile)");
            }

            private record SwitchSetup(
                    Piece ownPiece,
                    Piece targetPiece
            ) {
                private TargetPiece targetOwn(PlayerColor player) {
                    return new TargetPiece(player, ownPiece.getCurrentTile().getId());
                }

                private TargetPiece targetOther(PlayerColor player) {
                    return new TargetPiece(player, targetPiece().getCurrentTile().getId());
                }
            }
        }

        @Nested
        @DisplayName("Block")
        class Block {
            @Test
            @DisplayName("Block counters Double It")
            void blockCountersDoubleIt() {
                getCurrentPlayer().resetBalanceToZero();
                getCurrentPlayer().changeBalanceBy(-1000);
                giveCurrentPlayerCard(CardType.DOUBLE_IT);

                var attacker = getCurrentPlayer();
                var defender = getGame().getPlayer(PlayerColor.YELLOW);
                defender.addCard(Card.fromType(CardType.BLOCK));
                long attackerBalance = attacker.getMoney();
                long defenderBalance = defender.getMoney();

                playCard(CardType.DOUBLE_IT);

                assertEquals(attackerBalance, attacker.getMoney());
                assertEquals(defenderBalance, defender.getMoney());
                assertFalse(attacker.getCards().stream().anyMatch(card -> card.type() == CardType.DOUBLE_IT));
                assertFalse(defender.getCards().stream().anyMatch(card -> card.type() == CardType.BLOCK));
            }

            @Test
            @DisplayName("Block counters Switch")
            void blockCountersSwitch() {
                var attacker = getCurrentPlayer();
                var defender = getGame().getPlayer(PlayerColor.GREEN);
                Piece ownPiece = attacker.getPieces().getFirst();
                Piece targetPiece = defender.getPieces().getFirst();
                setPieceOntoTile(ownPiece, 3);
                setPieceOntoTile(targetPiece, 8);
                giveCurrentPlayerCard(CardType.SWITCH);
                defender.addCard(Card.fromType(CardType.BLOCK));

                playCard(CardType.SWITCH);
                submitChecked(new TargetPiece(attacker.getColor(), 3));
                assertTrue(defender.getCards().stream().anyMatch(card -> card.type() == CardType.BLOCK));
                submitChecked(new TargetPiece(defender.getColor(), 8));

                assertEquals(3, ownPiece.getCurrentTile().getId());
                assertEquals(8, targetPiece.getCurrentTile().getId());
                assertFalse(attacker.getCards().stream().anyMatch(card -> card.type() == CardType.SWITCH));
                assertFalse(defender.getCards().stream().anyMatch(card -> card.type() == CardType.BLOCK));
            }
        }
    }

    @Nested
    @DisplayName("Instant Cards")
    class InstantCards {
        @Test
        @DisplayName("Jackpot grants money when drawn")
        void jackpotGrantsMoneyWhenDrawn() {
            final long jackpotAmount = GameConfig.defaults().cards().jackpot();

            long balanceBefore = getDeciderInfo().money();

            setGambleResult(CardType.JACKPOT);

            submitChecked(new Gamble());

            long balanceAfter = getDeciderInfo().money();

            assertEquals(balanceBefore + jackpotAmount, balanceAfter,
                    "Expected Jackpot to grant " + jackpotAmount + " money when drawn");
        }

        @Test
        @DisplayName("Charity removes money when drawn")
        void charityRemovesMoneyWhenDrawn() {
            final long charityAmount = GameConfig.defaults().cards().charity();

            long balanceBefore = getDeciderInfo().money();

            setGambleResult(CardType.CHARITY);

            submitChecked(new Gamble());

            long balanceAfter = getDeciderInfo().money();

            assertEquals(balanceBefore + charityAmount, balanceAfter,
                    "Expected Charity to remove " + charityAmount + " money when drawn");
        }
    }
}
