package ch.zhaw.it.pm.humanangeryourself.app;

import javafx.application.Application;

/**
 * Launcher class for the JavaFX application of the game "Human Anger Yourself".
 */
public class Launcher {
    /**
     * Main method to launch the JavaFX application.
     *
     * @param args command line arguments; ignored in this application
     */
    public static void main(String[] args) {
        Application.launch(HumanAngerYourselfGame.class, args);
    }
}
