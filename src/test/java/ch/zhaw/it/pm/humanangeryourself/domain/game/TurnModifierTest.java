package ch.zhaw.it.pm.humanangeryourself.domain.game;

import org.junit.jupiter.api.Test;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.domain.card.ActionModifier;
import ch.zhaw.it.pm.humanangeryourself.domain.game.phase.ActionCardPhase;
import ch.zhaw.it.pm.humanangeryourself.domain.game.phase.GamePhase;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TurnModifierTest {
    @Test
    void modifierIsLocalToTurnAndCanBeReplaced() {
        Player player = mock(Player.class);
        Turn turn = new Turn(player);
        ActionModifier first = mock(ActionModifier.GambleModifier.class);
        ActionModifier second = mock(ActionModifier.RollModifier.class);

        assertNull(turn.getActionModifier());
        turn.setActionModifier(first);
        assertSame(first, turn.getActionModifier());
        turn.setActionModifier(second);
        assertSame(second, turn.getActionModifier());
        assertNull(new Turn(player).getActionModifier());
        assertThrows(NullPointerException.class, () -> turn.setActionModifier(null));
    }

    @Test
    void cardModifierIsStoredBeforeForcedAction() {
        Player player = mock(Player.class);
        Turn turn = new Turn(player);
        Game game = mock(Game.class);
        when(game.getTurn()).thenReturn(turn);

        ActionModifier.GambleModifier modifier = mock(ActionModifier.GambleModifier.class);
        Gamble action = new Gamble();

        when(modifier.forcedAction()).thenReturn(action);
        when(modifier.type()).thenReturn(CardType.MONEY_TIGER);

        GamePhase next = mock(GamePhase.class);
        when(next.process()).thenReturn(next);
        when(next.handle(player, action)).thenAnswer(invocation -> {
            assertSame(modifier, turn.getActionModifier());
            return next;
        });

        GamePhase result = new ActionCardPhase(game, next, player, modifier).process();

        assertSame(next, result);
        verify(next).handle(player, action);
    }
}
