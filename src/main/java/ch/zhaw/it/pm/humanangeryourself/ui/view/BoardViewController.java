package ch.zhaw.it.pm.humanangeryourself.ui.view;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyProperty;
import ch.zhaw.it.pm.humanangeryourself.api.action.MovePiece;
import ch.zhaw.it.pm.humanangeryourself.api.action.TargetPiece;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.GameSnapshot;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.NpcInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PieceInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PropertyInfo;
import ch.zhaw.it.pm.humanangeryourself.ui.viewmodel.GameViewModel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Controller of the board. Draws the pieces of the snapshot and lets the
 * deciding player
 * choose one of the available {@link MovePiece} or {@link TargetPiece} actions
 * by clicking on the board.
 * <p>
 * Every board location has the fx:id {@code "tile" + tile id}, so tile ids from
 * the snapshot
 * are mapped directly to their shape without knowing how the board is numbered.
 * </p>
 */
public class BoardViewController {
    /**
     * Width and height of the board in the FXML file, used to scale it to the
     * available space.
     */
    private static final double BOARD_SIZE = 720;
    /** Prefix of the fx:id of every board location, followed by the tile id. */
    private static final String TILE_ID_PREFIX = "tile";

    /** Largest radius of a piece, used when a tile holds a single piece. */
    private static final double MAX_PIECE_RADIUS = 10;
    /** Smallest radius of a piece, so pieces stay visible on crowded tiles. */
    private static final double MIN_PIECE_RADIUS = 4;
    /** Largest distance between the centers of two pieces on the same tile. */
    private static final double MAX_PIECE_SPACING = 36;
    /** Radius of a piece relative to the spacing between pieces. */
    private static final double RADIUS_TO_SPACING_RATIO = 0.35;

    /** Edge length of one property square. */
    private static final double PROPERTY_SQUARE_SIZE = 7;
    /** Gap between two property squares on the same tile. */
    private static final double PROPERTY_SQUARE_GAP = 2;
    /** Distance between the property squares and the short end of the tile. */
    private static final double PROPERTY_EDGE_INSET = 4;

    /** Diameter of the NPC shop marker. */
    private static final double NPC_MARKER_SIZE = 16;
    /**
     * Distance between the NPC marker and the short end of the tile (opposite of
     * the properties).
     */
    private static final double NPC_EDGE_INSET = 3;
    /** Symbol shown on the NPC shop marker. */
    private static final String NPC_SYMBOL = "$";

    private static final String PIECE_STYLE = "piece";
    private static final String NPC_STYLE = "npc";
    private static final String PROPERTY_STYLE = "property";
    private static final String CLICKABLE_STYLE = "clickable";
    private static final String SELECTED_SOURCE_STYLE = "selected-source";
    private static final String MOVE_TARGET_STYLE = "move-target";
    private static final String BUYABLE_STYLE = "buyable";
    private static final String ACTIVE_HOME_STYLE = "active-home";
    private static final String MOVABLE_PIECE_STYLE = "movable";
    private static final String TARGETABLE_PIECE_STYLE = "targetable";
    private static final String SELECTED_TARGET_STYLE = "selected-target";

    private final Map<Integer, Shape> tiles = new HashMap<>();

    /**
     * Piece the player targeted last while more targets are still needed (e.g. the
     * own piece chosen for a switch card), null if no target selection is in progress.
     */
    private TargetPiece selectedTarget;
    private final Map<PlayerColor, Shape> homes = new EnumMap<>(PlayerColor.class);

    @FXML
    private StackPane boardRoot;
    @FXML
    private Pane boardPane;
    @FXML
    private Pane propertyPane;
    @FXML
    private Pane npcPane;
    @FXML
    private Pane piecePane;
    @FXML
    private Shape redHome;
    @FXML
    private Shape yellowHome;
    @FXML
    private Shape greenHome;
    @FXML
    private Shape blueHome;

    private GameViewModel viewModel;

    private Function<Integer, Boolean> numberPressHandler;
    private Supplier<Boolean> enterPressHandler;

    private Set<Label> tileNumberLabels = new HashSet<>();

    /**
     * Creates the controller. Called by the FXML loader.
     */
    public BoardViewController() {
    }

    /**
     * Returns the tiles of the pieces the deciding player can move with the
     * available {@link MovePiece} actions, e.g. after rolling the die.
     */
    private static Set<Integer> movablePieceTiles(GameSnapshot snapshot) {
        return availableActions(snapshot, MovePiece.class).stream()
                .map(MovePiece::startTile)
                .collect(Collectors.toSet());
    }

    private static int squareCountOf(PropertySize size) {
        return switch (size) {
            case SMALL -> 1;
            case MEDIUM -> 2;
            case LARGE -> 3;
        };
    }

    /**
     * Creates a round "$" marker near the short end of the tile opposite of the
     * property squares,
     * so the shop stays visible next to properties and pieces.
     */
    private static Label createNpcMarker(Shape tile) {
        Bounds bounds = tile.getBoundsInLocal();
        double inset = NPC_EDGE_INSET + NPC_MARKER_SIZE / 2;
        Point2D center = bounds.getWidth() >= bounds.getHeight()
                ? tile.localToParent(bounds.getMaxX() - inset, bounds.getCenterY())
                : tile.localToParent(bounds.getCenterX(), bounds.getMaxY() - inset);

        Label marker = new Label(NPC_SYMBOL);
        marker.getStyleClass().add(NPC_STYLE);
        marker.setAlignment(Pos.CENTER);
        marker.setMinSize(NPC_MARKER_SIZE, NPC_MARKER_SIZE);
        marker.setPrefSize(NPC_MARKER_SIZE, NPC_MARKER_SIZE);
        marker.setMaxSize(NPC_MARKER_SIZE, NPC_MARKER_SIZE);
        marker.relocate(center.getX() - NPC_MARKER_SIZE / 2, center.getY() - NPC_MARKER_SIZE / 2);
        return marker;
    }

    /**
     * Describes the shop of an NPC with all its offers.
     */
    private static String shopDescription(NpcInfo npc) {
        return npc.name() + npc.offers().stream()
                .map(offer -> "\n" + offer.cardType() + ": " + offer.price())
                .collect(Collectors.joining());
    }

    private static <A extends Action> List<A> availableActions(GameSnapshot snapshot, Class<A> type) {
        return snapshot.decision().availableActions().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    private static void setStyle(Node node, String styleClass, boolean enabled) {
        node.getStyleClass().remove(styleClass);
        if (enabled) {
            node.getStyleClass().add(styleClass);
        }
    }

    private static String styleClassOf(PlayerColor color) {
        return color.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Called by the FXML loader. Collects the board locations and scales the board
     * to the available space.
     */
    @FXML
    public void initialize() {
        collectTiles();
        homes.putAll(Map.of(
                PlayerColor.RED, redHome,
                PlayerColor.YELLOW, yellowHome,
                PlayerColor.GREEN, greenHome,
                PlayerColor.BLUE, blueHome));
        bindBoardScale();
    }

    /**
     * Connects the board to the view model and redraws it after every change of the
     * game state.
     *
     * @param viewModel the view model of the game to display
     */
    public void setViewModel(GameViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.snapshotProperty().addListener((observable, oldSnapshot, newSnapshot) -> render(newSnapshot));
        viewModel.selectedTileProperty()
                .addListener((observable, oldTile, newTile) -> enableInteractions(viewModel.snapshotProperty().get()));
        render(viewModel.snapshotProperty().get());

        boardRoot.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode().isDigitKey()) {
                if (numberPressHandler != null) {
                    if (numberPressHandler.apply(Integer.parseInt(event.getText()))) {
                        event.consume();
                    }
                }
            } else if (event.getCode().toString().equals("ENTER") || event.getCode().toString().equals("SPACE")) {
                if (enterPressHandler != null) {
                    if (enterPressHandler.get()) {
                        event.consume();
                    }
                }
            }
        });
    }

    private void render(GameSnapshot snapshot) {
        highlightActiveHome(snapshot.currentPlayer());
        drawProperties(snapshot.properties());
        drawNpcs(snapshot.npcs());
        Set<TargetPiece> targets = Set.copyOf(availableActions(snapshot, TargetPiece.class));
        updateSelectedTarget(targets);
        drawPieces(snapshot.pieces(), movablePieceTiles(snapshot), snapshot.decision().decider(), targets);
        enableInteractions(snapshot);
    }

    /**
     * Keeps the last targeted piece selected only while the player still has to
     * choose further targets.
     * If the targeting is over or the selection was not accepted (the piece is still
     * offered as a target), the selection is cleared.
     */
    private void updateSelectedTarget(Set<TargetPiece> targets) {
        if (selectedTarget != null && (targets.isEmpty() || targets.contains(selectedTarget))) {
            selectedTarget = null;
        }
    }

    private void highlightActiveHome(PlayerColor currentPlayer) {
        homes.forEach((color, home) -> setStyle(home, ACTIVE_HOME_STYLE, color == currentPlayer));
    }

    private void drawPieces(List<PieceInfo> pieces, Set<Integer> movableTiles, PlayerColor decider,
            Set<TargetPiece> targets) {
        piecePane.getChildren().clear();
        Map<Integer, List<PieceInfo>> piecesByTile = pieces.stream()
                .collect(Collectors.groupingBy(PieceInfo::tile, LinkedHashMap::new, Collectors.toList()));
        piecesByTile.forEach((tileId, piecesOnTile) -> drawPiecesOnTile(tile(tileId), piecesOnTile,
                (pieceInfo, piece) -> {
                    TargetPiece asTarget = new TargetPiece(pieceInfo.color(), pieceInfo.tile());
                    setStyle(piece, MOVABLE_PIECE_STYLE,
                            pieceInfo.color() == decider && movableTiles.contains(pieceInfo.tile()));
                    setStyle(piece, TARGETABLE_PIECE_STYLE, targets.contains(asTarget));
                    setStyle(piece, SELECTED_TARGET_STYLE, asTarget.equals(selectedTarget));
                }));
    }

    /**
     * Draws the pieces of one tile in a square grid centered on the tile and
     * highlights the pieces the player can interact with.
     * <p>
     * The grid is laid out in the tile's own (unrotated) coordinates and then
     * transformed to the board, so rotated tiles (the diagonal track tiles) get
     * the same piece size as straight ones instead of being measured by their
     * larger axis-aligned bounding box.
     * </p>
     */
    private void drawPiecesOnTile(Shape tile, List<PieceInfo> piecesOnTile,
            BiConsumer<PieceInfo, Circle> highlight) {
        Bounds bounds = tile.getBoundsInLocal();
        int gridSize = (int) Math.ceil(Math.sqrt(piecesOnTile.size()));
        double spacing = Math.min(MAX_PIECE_SPACING,
                Math.min(bounds.getWidth(), bounds.getHeight()) / (gridSize + 1));
        double radius = Math.clamp(spacing * RADIUS_TO_SPACING_RATIO, MIN_PIECE_RADIUS, MAX_PIECE_RADIUS);
        double gridCenter = (gridSize - 1) / 2.0;

        for (int slot = 0; slot < piecesOnTile.size(); slot++) {
            Point2D center = tile.localToParent(
                    bounds.getCenterX() + (slot % gridSize - gridCenter) * spacing,
                    bounds.getCenterY() + (slot / gridSize - gridCenter) * spacing);
            PieceInfo pieceInfo = piecesOnTile.get(slot);
            Circle piece = new PieceCircle(pieceInfo, center.getX(), center.getY(), radius, isMovable.test(pieceInfo));
            highlight.accept(pieceInfo, piece);
            piecePane.getChildren().add(piece);
        }
    }

    private void drawProperties(List<PropertyInfo> properties) {
        propertyPane.getChildren().clear();
        for (PropertyInfo property : properties) {
            drawProperty(tile(property.tile()), property);
        }
    }

    /**
     * Draws a property as 1 (small), 2 (medium) or 3 (large) squares in the owner's
     * color.
     * <p>
     * The squares are lined up across the tile near one of its short ends, so they
     * are not hidden by the pieces in the middle of the tile. Like the pieces, they are
     * laid out in the tile's own (unrotated) coordinates and rotated together with the tile.
     * </p>
     */
    private void drawProperty(Shape tile, PropertyInfo property) {
        Bounds bounds = tile.getBoundsInLocal();
        boolean horizontal = bounds.getWidth() >= bounds.getHeight();
        int squareCount = squareCountOf(property.size());
        double along = (horizontal ? bounds.getMinX() : bounds.getMinY())
                + PROPERTY_EDGE_INSET + PROPERTY_SQUARE_SIZE / 2;
        double acrossCenter = horizontal ? bounds.getCenterY() : bounds.getCenterX();
        double step = PROPERTY_SQUARE_SIZE + PROPERTY_SQUARE_GAP;

        for (int i = 0; i < squareCount; i++) {
            double across = acrossCenter + (i - (squareCount - 1) / 2.0) * step;
            Point2D center = horizontal ? tile.localToParent(along, across) : tile.localToParent(across, along);
            Rectangle square = new Rectangle(
                    center.getX() - PROPERTY_SQUARE_SIZE / 2, center.getY() - PROPERTY_SQUARE_SIZE / 2,
                    PROPERTY_SQUARE_SIZE, PROPERTY_SQUARE_SIZE);
            square.setRotate(tile.getRotate());
            square.getStyleClass().addAll(PROPERTY_STYLE, styleClassOf(property.owner()));
            propertyPane.getChildren().add(square);
        }
    }

    private void drawNpcs(List<NpcInfo> npcs) {
        npcPane.getChildren().clear();
        for (NpcInfo npc : npcs) {
            Shape tile = tile(npc.tile());
            npcPane.getChildren().add(createNpcMarker(tile));
            Tooltip.install(tile, new Tooltip(shopDescription(npc)));
        }
    }

    /**
     * Makes the start tile of every available move and every targetable piece
     * clickable.
     */
    private void enableInteractions(GameSnapshot snapshot) {
        resetInteractions();

        List<Integer> selectableTiles = new ArrayList<>();

        selectableTiles.addAll(enableMovePiece(snapshot));
        selectableTiles.addAll(enableTargetPiece(snapshot));
        selectableTiles.addAll(enableShopAndPropertySelection(snapshot));

        List<Integer> selectableTilesSorted = selectableTiles.stream().distinct().sorted().toList();

        if (selectableTilesSorted.size() < 10) {
            for (int i = 0; i < selectableTilesSorted.size(); i++) {
                int tileId = selectableTilesSorted.get(i);
                Shape tile = tile(tileId);
                Label label = new Label(Integer.toString(i + 1));
                label.getStyleClass().add("tile-number");
                Bounds bounds = tile.getBoundsInParent();
                label.applyCss();
                label.autosize();
                label.relocate(bounds.getCenterX() + 3,
                        bounds.getCenterY() - 8.5);
                label.setMouseTransparent(true);

                boardPane.getChildren().add(label);

                label.toFront();

                tileNumberLabels.add(label);
            }

            numberPressHandler = index -> {
                if (index > 0 && index <= selectableTilesSorted.size()) {
                    int tileId = selectableTilesSorted.get(index - 1);
                    Shape tile = tile(tileId);
                    tile.getOnMouseClicked().handle(null); // simulate a click on the tile
                    return true;
                }
                return false;
            };
        }
    }

    private List<Integer> enableMovePiece(GameSnapshot snapshot) {
        Map<Integer, List<MovePiece>> movePieces = availableActions(snapshot, MovePiece.class).stream()
                .collect(Collectors.groupingBy(MovePiece::startTile));
        movePieces.forEach((startTile, moves) -> {
            Shape source = tile(startTile);
            onClick(source, () -> selectSource(source, moves));
        });
        return List.copyOf(movePieces.keySet());
    }

    private List<Integer> enableTargetPiece(GameSnapshot snapshot) {
        availableActions(snapshot, TargetPiece.class)
                .forEach(target -> onClick(tile(target.targetTile()), () -> {
                    selectedTarget = target;
                    viewModel.submit(target);
                }));
        return availableActions(snapshot, TargetPiece.class).stream().map(TargetPiece::targetTile).toList();
    }

    /**
     * Highlights every tile the player can buy a property or an NPC card on and
     * lets the player select one of them by clicking. The selected tile is highlighted differently.
     *
     * @return the list of tiles that can be selected for buying a property or an NPC card
     */
    private List<Integer> enableShopAndPropertySelection(GameSnapshot snapshot) {
        Set<Integer> tiles = snapshot.decision().availableActions().stream()
                .flatMap(action -> switch (action) {
                    case BuyProperty buyProperty -> Stream.of(buyProperty.tile());
                    case BuyCard buyCard -> Stream.of(buyCard.tile());
                    default -> Stream.empty();
                })
                .collect(Collectors.toSet());

        Integer selectedTile = viewModel.selectedTileProperty().get();
        for (int tileId : tiles) {
            Shape shopTile = tile(tileId);
            setStyle(shopTile, BUYABLE_STYLE, true);
            setStyle(shopTile, SELECTED_SOURCE_STYLE, selectedTile != null && selectedTile == tileId);
            onClick(shopTile, () -> viewModel.selectTile(tileId));
        }
        return availableActions(snapshot, BuyCard.class).stream().map(BuyCard::tile).toList();
    }

    /**
     * Highlights the selected start tile and lets the player click one of its move targets.
     */
    private void selectSource(Shape source, List<MovePiece> moves) {
        enableInteractions(viewModel.snapshotProperty().get());
        setStyle(source, SELECTED_SOURCE_STYLE, true);
        for (MovePiece move : moves) {
            Shape target = tile(move.targetTile());
            setStyle(target, MOVE_TARGET_STYLE, true);
            onClick(target, () -> submit(move));
        }
        enterPressHandler = () -> {
            submit(moves.getFirst());
            return true;
        };
    }

    private void submit(Action action) {
        resetInteractions();
        viewModel.submit(action);
    }

    private void resetInteractions() {
        numberPressHandler = null;
        enterPressHandler = null;

        tileNumberLabels.forEach(label -> boardPane.getChildren().remove(label));
        tileNumberLabels.clear();

        for (Shape tile : tiles.values()) {
            tile.setOnMouseClicked(null);
            tile.getStyleClass().removeAll(CLICKABLE_STYLE, SELECTED_SOURCE_STYLE, MOVE_TARGET_STYLE, BUYABLE_STYLE);
        }
    }

    private void onClick(Shape shape, Runnable action) {
        setStyle(shape, CLICKABLE_STYLE, true);
        shape.setOnMouseClicked(event -> action.run());
    }

    private Shape tile(int tileId) {
        Shape tile = tiles.get(tileId);
        if (tile == null) {
            throw new IllegalStateException("The board has no location for tile id " + tileId);
        }
        return tile;
    }

    /**
     * Maps every node with the fx:id {@code "tile<id>"} to its tile id.
     */
    private void collectTiles() {
        for (Node node : boardPane.getChildren()) {
            String fxId = node.getId();
            if (fxId != null && fxId.startsWith(TILE_ID_PREFIX)) {
                tiles.put(Integer.parseInt(fxId.substring(TILE_ID_PREFIX.length())), (Shape) node);
            }
        }
    }

    private void bindBoardScale() {
        NumberBinding scale = Bindings.min(
                boardRoot.widthProperty().divide(BOARD_SIZE),
                boardRoot.heightProperty().divide(BOARD_SIZE));
        boardPane.scaleXProperty().bind(scale);
        boardPane.scaleYProperty().bind(scale);
    }

    private static class PieceCircle extends Circle {
        private final PieceInfo pieceInfo;

        public PieceCircle(PieceInfo pieceInfo, double centerX, double centerY, double radius, boolean isMovable) {
            super(centerX, centerY, radius);
            this.pieceInfo = pieceInfo;
            getStyleClass().addAll(PIECE_STYLE, styleClassOf(pieceInfo.color()));
            if (isMovable) {
                initialize();
            }
        }

        private void initialize() {
            getStyleClass().addAll(MOVABLE_PIECE_STYLE, styleClassOf(pieceInfo.color()));
        }
    }
}
