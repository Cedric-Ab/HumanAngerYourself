package ch.zhaw.it.pm.humanangeryourself.ui.view;

import javafx.fxml.FXML;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.ui.viewmodel.GameViewModel;

import javafx.scene.layout.StackPane;

import java.util.Arrays;
import java.util.Locale;

/**
 * Controller for the game screen which combines the board and player views.
 * If enabled in the {@link UiSettings}, it covers the game with a handover
 * screen
 * in the color of the next player whenever the turn passes on.
 */
public class MainViewController {
    /** Controller of the included board view, injected by the FXML loader. */
    @FXML
    private BoardViewController boardViewController;

    /** Controller of the included player view, injected by the FXML loader. */
    @FXML
    private PlayerViewController playerViewController;

    /** Screen shown between two turns, hidden until a turn ends. */
    @FXML
    private StackPane handoverScreen;

    /**
     * Creates the controller. Called by the FXML loader.
     */
    public MainViewController() {
    }

    /**
     * Connects both sub views to the given view model.
     *
     * @param viewModel the view model of the game to display
     */
    public void setViewModel(GameViewModel viewModel) {
        boardViewController.setViewModel(viewModel);
        playerViewController.setViewModel(viewModel);
        viewModel.snapshotProperty().addListener((observable, oldSnapshot, newSnapshot) -> {
            if (oldSnapshot.currentPlayer() != newSnapshot.currentPlayer()
                    && UiSettings.handoverScreenEnabledProperty().get()) {
                showHandoverScreen(newSnapshot.currentPlayer());
            }
        });
    }

    private void showHandoverScreen(PlayerColor nextPlayer) {
        Arrays.stream(PlayerColor.values()).map(MainViewController::styleClass)
                .forEach(handoverScreen.getStyleClass()::remove);
        handoverScreen.getStyleClass().add(styleClass(nextPlayer));
        handoverScreen.setManaged(true);
        handoverScreen.setVisible(true);
    }

    @FXML
    private void hideHandoverScreen() {
        handoverScreen.setVisible(false);
        handoverScreen.setManaged(false);
    }

    private static String styleClass(PlayerColor color) {
        return color.name().toLowerCase(Locale.ROOT);
    }
}
