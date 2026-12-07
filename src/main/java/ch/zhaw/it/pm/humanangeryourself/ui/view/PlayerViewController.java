package ch.zhaw.it.pm.humanangeryourself.ui.view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import ch.zhaw.it.pm.humanangeryourself.api.CardType;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.BuyProperty;
import ch.zhaw.it.pm.humanangeryourself.api.action.DiscardCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.EndTurn;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.PlayCard;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.CardOffer;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.GameSnapshot;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.NpcInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PlayerInfo;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.CardResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.GambleResult.MoneyResult;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.PrimaryActionResult.RollResult;
import ch.zhaw.it.pm.humanangeryourself.ui.viewmodel.GameViewModel;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller of the player area. Shows whose turn it is, the money and cards of
 * the deciding player,
 * the result of the last roll or gamble, and offers the available actions as
 * buttons.
 * <p>
 * Every button submits an action taken from the available actions of the
 * snapshot,
 * buttons without a matching action are disabled.
 * </p>
 */
public class PlayerViewController {
    private static final String CHOOSE_ACTION_MESSAGE = "Choose an available action.";
    private static final String DISCARD_MESSAGE = "Too many cards! Click a card to discard it.";
    private static final String BANKRUPTCY_DETAILS = """
            The debt went over the limit at the end of the turn.
            All pieces were sent home, all properties and cards are lost
            and the money was reset to %,d$.""";

    @FXML
    private VBox root;
    @FXML
    private Label turnLabel;
    @FXML
    private Label moneyLabel;
    @FXML
    private Label resultLabel;
    @FXML
    private TilePane cardsBox;
    @FXML
    private VBox offersBox;
    @FXML
    private Button gambleButton;
    @FXML
    private Button rollButton;
    @FXML
    private Button endTurnButton;

    private GameViewModel viewModel;

    /**
     * Creates the controller. Called by the FXML loader.
     */
    public PlayerViewController() {
    }

    /**
     * Returns the button label of an action shown in the offers area.
     *
     * @return the label, or empty if the action is not shown as an offer
     */
    private static Optional<String> offerLabel(GameSnapshot snapshot, Action action) {
        return switch (action) {
            case BuyCard buyCard -> Optional.of(buyCardLabel(snapshot, buyCard));
            default -> Optional.empty();
        };
    }

    /**
     * Creates the label for buying a card from an NPC, e.g. "Buy SWITCH from Grumpy
     * old Woman (40000)".
     */
    private static String buyCardLabel(GameSnapshot snapshot, BuyCard buyCard) {
        NpcInfo npc = snapshot.npcAt(buyCard.tile()).orElseThrow();
        CardOffer offer = npc.offerFor(buyCard.card()).orElseThrow();

        return "Buy " + buyCard.card() + " from " + npc.name() + " (" + offer.price() + ")";
    }

    private static Optional<Action> findCardAction(GameSnapshot snapshot, CardType card) {
        return snapshot.decision().availableActions().stream()
                .filter(action -> action instanceof PlayCard(CardType card1) && card1 == card
                        || action instanceof DiscardCard(CardType card2) && card2 == card)
                .findFirst()
                .map(Action.class::cast);
    }

    private static <A extends Action> Optional<A> findAction(GameSnapshot snapshot, Class<A> type) {
        return snapshot.decision().availableActions().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst();
    }

    private static Optional<PlayerInfo> findPlayer(GameSnapshot snapshot, PlayerColor color) {
        return snapshot.players().stream()
                .filter(player -> player.color() == color)
                .findFirst();
    }

    private static String playerName(GameSnapshot snapshot, PlayerColor color) {
        return findPlayer(snapshot, color).map(PlayerInfo::name).orElse(String.valueOf(color));
    }

    @FXML
    public void initialize() {
        addOnKeyPressed("G", () -> gambleButton.fire());
        addOnKeyPressed("R", () -> rollButton.fire());
        addOnKeyPressed("F", () -> endTurnButton.fire());
        addOnKeyPressed("B", () -> offersBox.requestFocus());
        addOnKeyPressed("S", fireBuyProperty("SMALL"));
        addOnKeyPressed("M", fireBuyProperty("MEDIUM"));
        addOnKeyPressed("L", fireBuyProperty("LARGE"));
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode().isDigitKey() && offersBox.isFocused()) {
                int index = Integer.parseInt(event.getText()) - 1;
                if (index >= 0 && index < offersBox.getChildren().size()) {
                    ((Button) offersBox.getChildren().get(index)).fire();
                }
                event.consume();
            }
        });
    }

    private void addOnKeyPressed(String key, Runnable action) {
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode().getChar().matches(key)) {
                action.run();
                event.consume();
            }
        });
    }

    private @NotNull Runnable fireBuyProperty(String size) {
        return () -> {
            if (offersBox.isFocused()) {
                offersBox.getChildren().stream()
                        .filter(Button.class::isInstance)
                        .map(Button.class::cast)
                        .filter(button -> button.getText().contains(size))
                        .findFirst()
                        .ifPresent(Button::fire);
            }
        };
    }

    /**
     * Connects the player area to the view model and updates it after every change
     * of the game state.
     *
     * @param viewModel the view model of the game to display
     */
    public void setViewModel(GameViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.snapshotProperty().addListener((observable, oldSnapshot, newSnapshot) -> update(newSnapshot));
        viewModel.selectedTileProperty()
                .addListener((observable, oldTile, newTile) -> renderOffers(viewModel.snapshotProperty().get()));
        viewModel.errorMessageProperty().addListener((observable, oldMessage, newMessage) -> showError(newMessage));
        viewModel.bankruptPlayerProperty().addListener((observable, oldPlayer, newPlayer) -> {
            if (newPlayer != null) {
                showBankruptcy(viewModel.snapshotProperty().get(), newPlayer);
            }
        });
        update(viewModel.snapshotProperty().get());
    }

    /**
     * Tells the players that the given player went bankrupt, in the result area and in a popup,
     * so the notice is not missed when the next player's turn starts.
     */
    private void showBankruptcy(GameSnapshot snapshot, PlayerColor bankruptPlayer) {
        String name = playerName(snapshot, bankruptPlayer);
        resultLabel.setText(name + " went bankrupt!");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(resultLabel.getScene().getWindow());
        alert.setTitle("Bankruptcy");
        alert.setHeaderText(name + " went bankrupt!");
        alert.setContentText(BANKRUPTCY_DETAILS.formatted(
                findPlayer(snapshot, bankruptPlayer).map(PlayerInfo::money).orElse(0L)));
        alert.show();
    }

    private void update(GameSnapshot snapshot) {
        turnLabel.setText("Turn: " + playerName(snapshot, snapshot.currentPlayer()));
        moneyLabel.setText("Money: " + findPlayer(snapshot, snapshot.viewer()).map(PlayerInfo::money)
                .map(String::valueOf).orElse("--"));
        resultLabel.setText(resultMessage(snapshot));

        bindButton(rollButton, findAction(snapshot, Roll.class));
        bindButton(gambleButton, findAction(snapshot, Gamble.class));
        bindButton(endTurnButton, findAction(snapshot, EndTurn.class));

        if (!rollButton.isDisabled()) {
            rollButton.requestFocus();
        }

        renderCards(snapshot);
        renderOffers(snapshot);
    }

    private void showError(String message) {
        if (!message.isBlank()) {
            resultLabel.setText(message);
        }
    }

    private String resultMessage(GameSnapshot snapshot) {
        if (snapshot.winner() != null) {
            return "Winner: " + playerName(snapshot, snapshot.winner());
        }
        String result = snapshot.primaryActionResult() != null ? describe(snapshot.primaryActionResult()) : null;
        if (findAction(snapshot, DiscardCard.class).isPresent()) {
            return result != null ? result + "\n" + DISCARD_MESSAGE : DISCARD_MESSAGE;
        }
        return result != null ? result : CHOOSE_ACTION_MESSAGE;
    }

    private String describe(PrimaryActionResult result) {
        return switch (result) {
            case RollResult roll when roll.dieRoll() == roll.effectiveRoll() -> "You rolled a " + roll.dieRoll();
            case RollResult(int die, int effective) -> "You rolled a %d which turned into %d".formatted(die, effective);
            case MoneyResult money when money.amount() > 0 -> "Hurray, you won %,d$".formatted(money.amount());
            case MoneyResult money -> "Oh no, you lost %,d$".formatted(-money.amount());
            case CardResult card -> "You received " + card.cardType();
        };
    }

    /**
     * Shows a card for every card of the viewer. A card can be clicked if it may
     * be played or discarded.
     */
    private void renderCards(GameSnapshot snapshot) {
        cardsBox.getChildren().clear();
        for (CardType card : snapshot.viewerCards()) {
            cardsBox.getChildren().add(createCard(card, findCardAction(snapshot, card)));
        }
    }

    /**
     * Creates a card showing its name.
     * The card is a button, so it is disabled like every other action without a
     * matching action.
     * The tooltip shows the description and tells whether clicking the card plays
     * or discards it. It is installed on a wrapper, because JavaFX does not show
     * tooltips of disabled controls.
     */
    private StackPane createCard(CardType card, Optional<Action> action) {
        Label title = new Label(cardName(card));
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        Button button = new Button();
        button.setGraphic(title);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.getStyleClass().add("card");
        bindButton(button, action);

        StackPane wrapper = new StackPane(button);
        // A disabled button is skipped when picking the node under the mouse, and a region
        // without a background is not hit, so the wrapper has to be picked on its bounds
        // to get the mouse events.
        wrapper.setPickOnBounds(true);
        String blockable = card.isBlockable() ? " Can be blocked." : "";
        String hint = action.map(a -> a instanceof DiscardCard ? "\nClick to discard" : "\nClick to play").orElse("");
        Tooltip.install(wrapper, new Tooltip(cardName(card) + "\n" + cardDescription(card) + blockable + hint));
        return wrapper;
    }

    /**
     * Turns the card type into a readable name, e.g. SPEED_BOOST into "Speed
     * Boost".
     */
    private static String cardName(CardType card) {
        return Arrays.stream(card.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }

    /**
     * Returns the effect of the card as shown to the player. Taken from the
     * documentation of {@link CardType}.
     */
    private static String cardDescription(CardType card) {
        return switch (card) {
            case DOUBLE_IT -> "Your debt is doubled and passed to the next player. Your balance is set to zero.";
            case TRY_AGAIN -> "Your next gamble is guaranteed to give you an action card.";
            case MONEY_TIGER -> "Your next gamble is guaranteed to pay out, and the payout is doubled.";
            case BLOCK -> "Blocks a blockable card played by another player.";
            case SPEED_BOOST -> "Doubles the number you roll for your next move.";
            case SWITCH -> "Swap one of your pieces with a piece of another player.";
            case JACKPOT -> "You win the jackpot. Takes effect instantly.";
            case CHARITY -> "You have to pay money. Takes effect instantly.";
        };
    }

    /**
     * Shows a button for every card the NPC on the selected tile sells,
     * followed by the property buttons.
     */
    private void renderOffers(GameSnapshot snapshot) {
        offersBox.getChildren().setAll(snapshot.decision().availableActions().stream()
                .filter(action -> !(action instanceof BuyCard buyCard) || isSelected(buyCard.tile()))
                .flatMap(action -> offerLabel(snapshot, action).map(label -> createOfferButton(label, action)).stream())
                .sorted(Comparator.comparing(Button::getText))
                .toList());
        renderPropertyButtons(snapshot);
    }

    private Button createOfferButton(String label, Action action) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        bindButton(button, Optional.of(action));
        return button;
    }

    /**
     * Shows a button for every property size if a property can be bought somewhere.
     * The buttons buy on the selected tile. They are disabled if no buyable tile is selected,
     * and for sizes the player cannot afford, because those are not offered by the game.
     */
    private void renderPropertyButtons(GameSnapshot snapshot) {
        if (findAction(snapshot, BuyProperty.class).isEmpty()) {
            return;
        }
        for (PropertySize size : PropertySize.values()) {
            Button button = new Button("Buy " + size + " property");
            button.setMaxWidth(Double.MAX_VALUE);
            bindButton(button, findPropertyAction(snapshot, size));
            offersBox.getChildren().add(button);
        }
    }

    private void bindButton(Button button, Optional<? extends Action> action) {
        button.setDisable(action.isEmpty());
        button.setOnAction(event -> action.ifPresent(viewModel::submit));
    }

    private Optional<BuyProperty> findPropertyAction(GameSnapshot snapshot, PropertySize size) {
        return snapshot.decision().availableActions().stream()
                .filter(action -> action instanceof BuyProperty buyProperty
                        && buyProperty.size() == size && isSelected(buyProperty.tile()))
                .map(BuyProperty.class::cast)
                .findFirst();
    }

    private boolean isSelected(int tile) {
        Integer selectedTile = viewModel.selectedTileProperty().get();
        return selectedTile != null && selectedTile == tile;
    }
}
