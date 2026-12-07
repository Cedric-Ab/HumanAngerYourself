package ch.zhaw.it.pm.humanangeryourself.app;

import javafx.application.Application;
import javafx.stage.Stage;

import ch.zhaw.it.pm.humanangeryourself.api.GameService;
import ch.zhaw.it.pm.humanangeryourself.api.PlayerSetup;
import ch.zhaw.it.pm.humanangeryourself.config.GameConfig;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.game.GameController;
import ch.zhaw.it.pm.humanangeryourself.domain.game.GameFactory;
import ch.zhaw.it.pm.humanangeryourself.service.LocalGameService;
import ch.zhaw.it.pm.humanangeryourself.ui.view.MainViewLoader;
import ch.zhaw.it.pm.humanangeryourself.ui.view.StartScreenViewLoader;
import ch.zhaw.it.pm.humanangeryourself.ui.viewmodel.GameViewModel;

import java.util.List;
import java.util.Objects;

/**
 * Starts the JavaFX game UI and connects player setup, game creation, and game views.
 * <p>
 * Shows the start screen and opens a game view for the selected players.
 */
public class HumanAngerYourselfGame extends Application {
    /**
     * Creates a new instance.
     */
    public HumanAngerYourselfGame() {
    }

    /**
     * Starts the application by showing the start screen on the primary stage.
     *
     * @param stage the JavaFX-provided primary stage; must not be {@code null}
     */
    @Override
    public void start(Stage stage) {
        Objects.requireNonNull(stage, "stage must not be null");
        StartScreenViewLoader startScreen = new StartScreenViewLoader(playerSetups ->
                showGame(stage, createViewModel(GameConfig.defaults(), playerSetups)));
        stage.setTitle("Human Anger Yourself");
        stage.setScene(startScreen.getScene());
        stage.show();
    }

    /**
     * Creates a new game for the given players and connects it to a view model.
     *
     * @param config       settings of the game
     * @param playerSetups name and color of every player
     * @return the view model of the new game
     */
    private GameViewModel createViewModel(GameConfig config, List<PlayerSetup> playerSetups) {
        Game game = GameFactory.create(config, playerSetups);
        GameService service = new LocalGameService(new GameController(game));
        return new GameViewModel(service);
    }

    /**
     * Shows the game screen for the given view model.
     *
     * @param stage     the stage to show the game screen on
     * @param viewModel the view model of the game
     */
    private void showGame(Stage stage, GameViewModel viewModel) {
        stage.setScene(new MainViewLoader(viewModel).getScene());
    }
}
