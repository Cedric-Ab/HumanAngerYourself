package ch.zhaw.it.pm.humanangeryourself.domain.model;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * The game board with all its tiles.
 * <p>
 * Responsibilities:
 * </p>
 * <ul>
 *     <li>builds the standard board when it is created</li>
 *     <li>knows which quarter and which home tiles belong to each color</li>
 *     <li>finds tiles by id and answers questions about them, for example which properties a player owns</li>
 * </ul>
 * <p>
 * Tile ids (same numbers as the fx:ids "tile&lt;id&gt;" in BoardView.fxml):
 * </p>
 * <ul>
 *     <li>{@code 1 - 60}: main track, counter-clockwise, every 5th tile is a safe space</li>
 *     <li>{@code 100}: shared finish in the center</li>
 *     <li>{@code X01 - X04}: home slots of color X</li>
 *     <li>{@code X05 - X14}: staircase of color X, X05 is next to the track, X14 next to the finish</li>
 * </ul>
 * <p>
 * Color X: 1 = red, 2 = yellow, 3 = blue, 4 = green (counter-clockwise, X - 1 is also the quarter).
 * </p>
 */
public class Board {
    private static final Map<PlayerColor, Integer> START_TILE_IDS = Map.of(
            PlayerColor.RED, 1,
            PlayerColor.YELLOW, 16,
            PlayerColor.BLUE, 31,
            PlayerColor.GREEN, 46
    );

    private static final Map<PlayerColor, Integer> END_TILE_IDS = Map.of(
            PlayerColor.RED, 60,
            PlayerColor.YELLOW, 15,
            PlayerColor.BLUE, 30,
            PlayerColor.GREEN, 45
    );

    private static final Map<PlayerColor, Integer> STAIRCASE_START_TILE_IDS = Map.of(
            PlayerColor.RED, 105,
            PlayerColor.YELLOW, 205,
            PlayerColor.BLUE, 305,
            PlayerColor.GREEN, 405
    );

    private static final Map<PlayerColor, Integer> STAIRCASE_END_TILE_IDS = Map.of(
            PlayerColor.RED, 114,
            PlayerColor.YELLOW, 214,
            PlayerColor.BLUE, 314,
            PlayerColor.GREEN, 414
    );

    private static final int FINISH_TILE_ID = 100;

    private static final int QUARTER_COUNT = 4;
    private static final int TILES_PER_QUARTER = 15;
    private static final int SAFE_INTERVAL = 5;
    private static final int COLOR_ID_BLOCK = 100;
    private static final int HOME_SLOT_COUNT = 4;
    private static final int STAIRCASE_LENGTH = 10;
    private static final int NO_QUARTER = -1;

    private final List<Tile> tiles = new ArrayList<>();

    /**
     * Creates the board and places the given NPCs on it.
     *
     * @param npcsByTileId NPCs to place, by the id of the safe tile they stand on; the map and its keys and values
     *                     must not be {@code null}
     * @throws IllegalArgumentException if an NPC is placed on a tile that does not exist or is not a safe space
     */
    public Board(Map<Integer, Npc> npcsByTileId) {
        Objects.requireNonNull(npcsByTileId, "npcsByTileId must not be null");
        for (Map.Entry<Integer, Npc> entry : npcsByTileId.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "NPC tile id must not be null");
            Objects.requireNonNull(entry.getValue(), "NPC must not be null");
        }
        for (int quarter = 0; quarter < QUARTER_COUNT; quarter++) {
            addTrackTiles(quarter, npcsByTileId);
        }
        tiles.add(new Tile(FINISH_TILE_ID, TileType.FINISH_AREA, NO_QUARTER, null));
        for (int quarter = 0; quarter < QUARTER_COUNT; quarter++) {
            addHomeAndStaircaseTiles(quarter);
        }
        requireUniqueIds();
        requireAllNpcsPlaced(npcsByTileId);
    }

    /**
     * Returns all properties owned by the given player.
     *
     * @param player owner to look for; must not be {@code null}
     * @return an unmodifiable list of the player's properties
     */
    public List<Property> getPropertiesOfPlayer(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return tiles.stream()
                .map(Tile::getProperty)
                .flatMap(Optional::stream)
                .filter(property -> property.getOwner() == player)
                .toList();
    }

    /**
     * Returns the quarter of the board that belongs to the given color.
     *
     * @param color color of a player; must not be {@code null}
     * @return quarter of the color, from 0 to 3 in moving direction
     */
    public int getQuarterOf(PlayerColor color) {
        return switch (color) {
            case RED -> 0;
            case YELLOW -> 1;
            case BLUE -> 2;
            case GREEN -> 3;
        };
    }

    /**
     * Returns the home tiles of the given color, where its pieces start.
     *
     * @param color color of a player; must not be {@code null}
     * @return an unmodifiable list of the color's home tiles, ordered by id
     */
    public List<Tile> getHomeTiles(PlayerColor color) {
        int quarter = getQuarterOf(color);
        return tiles.stream()
                .filter(tile -> tile.getType() == TileType.HOME && tile.getQuarter() == quarter)
                .toList();
    }

    /**
     * Returns the tile with the given id.
     *
     * @param tileId id of the tile
     * @return the tile
     * @throws IllegalArgumentException if no tile has this id
     */
    public Tile getTileById(int tileId) {
        return tiles.stream()
                .filter(tile -> tile.getId() == tileId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No tile with id " + tileId));
    }

    /**
     * Returns all tiles of the given quarter.
     *
     * @param quarter quarter of the tiles, from 0 to 3
     * @return an unmodifiable list of all tiles of the quarter
     * @throws IllegalArgumentException if {@code quarter} is outside 0 to 3
     */
    public List<Tile> getTilesOfQuarter(int quarter) {
        if (quarter < 0 || quarter >= QUARTER_COUNT) {
            throw new IllegalArgumentException("quarter must be between 0 and 3");
        }
        return tiles.stream()
                .filter(tile -> tile.getQuarter() == quarter)
                .toList();
    }

    /**
     * Returns all tiles of the board.
     *
     * @return an unmodifiable list of all tiles
     */
    public List<Tile> getTiles() {
        return List.copyOf(tiles);
    }

    /**
     * Returns the length of the main track,
     * which is the number of tiles that a piece must move to complete a full round.
     *
     * @return the length of the main track
     */
    public int getTrackLength() {
        return QUARTER_COUNT * TILES_PER_QUARTER;
    }

    /**
     * Returns the starting tile of the main track for the given player's color.
     *
     * @param player the player whose starting tile is required; must not be {@code null}
     * @return the starting tile of the main track for the player's color
     */
    public Tile getStartTile(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return getTileById(START_TILE_IDS.get(player.getColor()));
    }

    /**
     * Returns the endpoint tile of the main track for the given player's color.
     *
     * @param player the player whose track endpoint is required; must not be {@code null}
     * @return the endpoint tile of the main track for the player's color
     */
    public Tile getEndTile(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return getTileById(END_TILE_IDS.get(player.getColor()));
    }

    /**
     * Returns the first tile of the staircase corresponding to the given player's color.
     *
     * @param player the player whose staircase is required; must not be {@code null}
     * @return the first tile of the staircase for the player's color
     */
    public Tile getFirstStaircaseTile(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return getTileById(STAIRCASE_START_TILE_IDS.get(player.getColor()));
    }

    /**
     * Returns the last tile of the staircase corresponding to the given player's color.
     *
     * @param player the player whose staircase is required; must not be {@code null}
     * @return the last tile of the staircase for the player's color
     */
    public Tile getLastStaircaseTile(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return getTileById(STAIRCASE_END_TILE_IDS.get(player.getColor()));
    }

    /**
     * Returns the finish tile in the center of the board.
     *
     * @return the finish tile
     */
    public Tile getFinishTile() {
        return getTileById(FINISH_TILE_ID);
    }

    /**
     * Checks that no two tiles of this board have the same id.
     *
     * @throws IllegalArgumentException if an id is used more than once
     */
    private void requireUniqueIds() {
        Set<Integer> ids = new HashSet<>();
        for (Tile tile : tiles) {
            if (!ids.add(tile.getId())) {
                throw new IllegalArgumentException("Duplicate tile id: " + tile.getId());
            }
        }
    }

    /**
     * Checks that every given NPC was placed on its tile.
     *
     * @param npcsByTileId NPCs that should be on the board, by tile id
     * @throws IllegalArgumentException if a tile does not exist or is not part of the track
     */
    private void requireAllNpcsPlaced(Map<Integer, Npc> npcsByTileId) {
        for (int tileId : npcsByTileId.keySet()) {
            if (getTileById(tileId).getNpc().isEmpty()) {
                throw new IllegalArgumentException("NPC on tile %d could not be placed, tile is not on the track"
                        .formatted(tileId));
            }
        }
    }

    /**
     * Adds the track tiles of one quarter, in moving direction.
     * Every 5th tile is a safe space.
     *
     * @param quarter      quarter to add the tiles for, from 0 to 3
     * @param npcsByTileId NPCs to place, by tile id
     */
    private void addTrackTiles(int quarter, Map<Integer, Npc> npcsByTileId) {
        for (int i = 1; i <= TILES_PER_QUARTER; i++) {
            int id = quarter * TILES_PER_QUARTER + i;
            TileType type = id % SAFE_INTERVAL == 0 ? TileType.SAFE : TileType.TRACK;
            tiles.add(new Tile(id, type, quarter, npcsByTileId.get(id)));
        }
    }

    /**
     * Adds the home slots and the staircase of the color that belongs to the given quarter.
     *
     * @param quarter quarter of the color, from 0 to 3
     */
    private void addHomeAndStaircaseTiles(int quarter) {
        int firstId = (quarter + 1) * COLOR_ID_BLOCK;
        for (int i = 1; i <= HOME_SLOT_COUNT; i++) {
            tiles.add(new Tile(firstId + i, TileType.HOME, quarter, null));
        }
        for (int i = 1; i <= STAIRCASE_LENGTH; i++) {
            tiles.add(new Tile(firstId + HOME_SLOT_COUNT + i, TileType.STAIRCASE, quarter, null));
        }

    }
}
