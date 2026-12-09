package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Provides the UI with a viewer-specific snapshot of the current game state.
 *
 * @param viewer              player who should see the screen now and take an action; may be {@code null} if nobody
 *                            has to decide
 * @param currentPlayer       player whose turn it currently is; must not be {@code null}
 * @param players             general information about all players; must not be {@code null}; must not contain
 *                            {@code null} elements
 * @param pieces              general information about all game pieces on the board; must not be {@code null};
 *                            must not contain {@code null} elements
 * @param properties          general information about all properties on the board; must not be {@code null};
 *                            must not contain {@code null} elements
 * @param npcs                general information about all NPCs on the board; must not be {@code null}; must not
 *                            contain {@code null} elements
 * @param viewerCards         cards the viewer is currently holding; must not be {@code null}; must not contain
 *                            {@code null} elements
 * @param primaryActionResult result of the player's primary action; may be {@code null} if the player has not yet
 *                            rolled or gambled
 * @param decision            information about the actions the player may take; must not be {@code null}
 * @param winner              player who won the game, or {@code null} if the game is not over
 */
public record GameSnapshot(
        PlayerColor viewer,
        PlayerColor currentPlayer,
        List<PlayerInfo> players,
        List<PieceInfo> pieces,
        List<PropertyInfo> properties,
        List<NpcInfo> npcs,
        List<CardType> viewerCards,
        PrimaryActionResult primaryActionResult,
        DecisionInfo decision,
        PlayerColor winner
) {
    /**
     * Creates a snapshot of the current game state.
     *
     * @param viewer              player who should see the screen now and take an action; may be {@code null} if
     *                            nobody has to decide
     * @param currentPlayer       player whose turn it currently is; must not be {@code null}
     * @param players             general information about all players; must not be {@code null}; must not contain
     *                            {@code null} elements
     * @param pieces              general information about all game pieces on the board; must not be {@code null};
     *                            must not contain {@code null} elements
     * @param properties          general information about all properties on the board; must not be {@code null};
     *                            must not contain {@code null} elements
     * @param npcs                general information about all NPCs on the board; must not be {@code null}; must not
     *                            contain {@code null} elements
     * @param viewerCards         cards the viewer is currently holding; must not be {@code null}; must not contain
     *                            {@code null} elements
     * @param primaryActionResult result of the player's primary action; may be {@code null} if the player has not yet
     *                            rolled or gambled
     * @param decision            information about the actions the player may take; must not be {@code null}
     * @param winner              player who won the game, or {@code null} if the game is not over
     */
    public GameSnapshot {
        Objects.requireNonNull(currentPlayer, "currentPlayer must not be null");
        players = List.copyOf(players);
        pieces = List.copyOf(pieces);
        properties = List.copyOf(properties);
        npcs = List.copyOf(npcs);
        viewerCards = List.copyOf(viewerCards);
        Objects.requireNonNull(decision, "decision must not be null");
    }

    /**
     * Returns the NPC that stands on the given tile.
     *
     * @param tile id of the tile
     * @return the NPC, or an empty Optional if there is no NPC on the tile
     */
    public Optional<NpcInfo> npcAt(int tile) {
        return npcs.stream()
                .filter(npc -> npc.tile() == tile)
                .findFirst();
    }
}
