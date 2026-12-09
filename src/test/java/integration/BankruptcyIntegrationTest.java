package integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyProperty;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PieceInfo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Bankruptcy Integration Tests")
public class BankruptcyIntegrationTest extends BaseIntegrationTest {
    private PlayerColor bankruptCurrentPlayerThroughGambling() {
        PlayerColor bankruptPlayer = decider();

        long amountToSubtract = getDeciderInfo().money() + getConfig().debtLimit() + 1;
        gamble(-amountToSubtract);
        endTurn();

        return bankruptPlayer;
    }

    private PlayerColor forcePlayerIntoBankruptcy() {
        return bankruptCurrentPlayerThroughGambling();
    }

    @Test
    @DisplayName("Bankrupt player remains in the game")
    void bankruptPlayerRemainsInTheGame() {
        PlayerColor bankruptPlayer = forcePlayerIntoBankruptcy();

        rushThroughTurn();
        rushThroughTurn();
        rushThroughTurn();

        assertEquals(bankruptPlayer, decider(),
                "Expected bankrupt player to remain in the game, but they were removed.");
    }

    @Nested
    @DisplayName("Bankruptcy Triggers")
    class BankruptcyTriggers {
        private PlayerColor bankruptPlayerThroughRent() {
            int tileId = 6;

            setPieceOntoTile(getFirstPiece(), tileId);

            gamble(1_000_000); // give player enough money to buy the property
            submitChecked(new BuyProperty(tileId, PropertySize.LARGE));
            endTurn();

            PlayerColor bankruptPlayer = decider();

            setPieceOntoTile(getFirstPiece(), tileId);

            long amountToSubtract = getDeciderInfo().money() + getConfig().debtLimit() - 10;
            gamble(-amountToSubtract); // ensure the player has less money than the rent
            endTurn();

            return bankruptPlayer;
        }

        @Test
        @DisplayName("Bankruptcy is triggered by gambling")
        void bankruptcyTriggeredByGambling() {
            PlayerColor bankruptPlayer = bankruptCurrentPlayerThroughGambling();
            assertEquals(getConfig().startMoney(), getPlayerInfo(bankruptPlayer).money(),
                    "Expected bankruptcy to have been triggered, " +
                            "but the player's money was not reset to the starting amount.");
        }

        @Test
        @DisplayName("Bankruptcy is triggered by paying rent")
        void bankruptcyTriggeredByPayingRent() {
            PlayerColor bankruptPlayer = bankruptPlayerThroughRent();
            assertEquals(getConfig().startMoney(), getPlayerInfo(bankruptPlayer).money(),
                    "Expected bankruptcy to have been triggered, " +
                            "but the player's money was not reset to the starting amount.");
        }
    }

    @Nested
    @DisplayName("Bankruptcy Effects")
    class BankruptcyEffects {
        @Test
        @DisplayName("Money is reset")
        void moneyIsReset() {
            PlayerColor bankruptPlayer = forcePlayerIntoBankruptcy();

            assertEquals(getConfig().startMoney(), getPlayerInfo(bankruptPlayer).money(),
                    "Expected bankrupt player's money to be reset to the starting amount.");
        }

        @Test
        @DisplayName("Pieces are reset")
        void piecesAreReset() {
            List<PieceInfo> piecesAtHome = getSnapshot().pieces().stream()
                    .filter(pieceInfo -> pieceInfo.color() == decider())
                    .toList();

            getPieces().get(0).moveTo(getGame().getBoard().getTileById(5));
            getPieces().get(1).moveTo(getGame().getBoard().getTileById(10));
            getPieces().get(2).moveTo(getGame().getBoard().getTileById(107));
            getPieces().get(3).moveTo(getGame().getBoard().getTileById(100));

            PlayerColor bankruptPlayer = forcePlayerIntoBankruptcy();

            List<PieceInfo> pieceInfos = getSnapshot().pieces().stream()
                    .filter(pieceInfo -> pieceInfo.color() == bankruptPlayer)
                    .toList();

            assertTrue(pieceInfos.stream().anyMatch(piecesAtHome::contains),
                    "Expected at least one of the bankrupt player's pieces to be reset to their home tile, but none were.");
        }

        @Test
        @DisplayName("Properties are reset")
        void propertiesAreReset() {
            getPieces().get(0).moveTo(getGame().getBoard().getTileById(6));
            getPieces().get(1).moveTo(getGame().getBoard().getTileById(8));

            gamble(1_000_000);
            submitChecked(new BuyProperty(6, PropertySize.LARGE));
            submitChecked(new BuyProperty(8, PropertySize.SMALL));
            endTurn();

            rushThroughTurn();
            rushThroughTurn();
            rushThroughTurn();

            forcePlayerIntoBankruptcy();

            assertEquals(List.of(), getSnapshot().properties(),
                    "Expected bankrupt player's properties to be reset, but they still own properties.");
        }

        @Test
        @DisplayName("Hand Cards are reset")
        void handCardsAreReset() {
            gamble(CardType.DOUBLE_IT);
            endTurn();

            rushThroughTurn();
            rushThroughTurn();
            rushThroughTurn();

            PlayerColor bankruptPlayer = forcePlayerIntoBankruptcy();

            assertEquals(0, getPlayerInfo(bankruptPlayer).cardCount(),
                    "Expected bankrupt player's hand cards to be reset, but they still have cards.");
        }
    }
}
