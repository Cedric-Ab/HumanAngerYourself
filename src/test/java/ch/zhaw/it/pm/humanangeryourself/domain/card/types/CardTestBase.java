package ch.zhaw.it.pm.humanangeryourself.domain.card.types;

import org.junit.jupiter.api.BeforeEach;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.config.CardConfig;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Sets up a mocked game with three real players for the card tests that need a game.
 * The game is mocked so that only the card itself is under test.
 */
abstract class CardTestBase {

    protected Game game;
    protected Player red;
    protected Player yellow;
    protected Player blue;

    /**
     * Gives the player exactly the given amount of money.
     */
    protected static void setMoney(Player player, long money) {
        player.resetBalanceToZero();
        player.changeBalanceBy(money);
    }

    @BeforeEach
    void setUpGame() {
        red = new Player("Red", PlayerColor.RED, 0, List.of());
        yellow = new Player("Yellow", PlayerColor.YELLOW, 0, List.of());
        blue = new Player("Blue", PlayerColor.BLUE, 0, List.of());

        game = mock(Game.class);
        when(game.getPlayers()).thenReturn(List.of(red, yellow, blue));
        when(game.getConfig()).thenReturn(GameConfig.defaults());
    }

    /**
     * Lets the game use the default configuration, but with the given card amounts.
     */
    protected void useCardConfig(CardConfig cards) {
        GameConfig defaults = GameConfig.defaults();
        when(game.getConfig()).thenReturn(new GameConfig(defaults.startMoney(), defaults.debtLimit(),
                defaults.maxHandSize(), defaults.maxPropertiesPerQuarter(), defaults.gambling(), cards,
                defaults.propertyPrices(), defaults.npcs()));
    }
}
