package ch.zhaw.it.pm.humanangeryourself.ui.view;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Settings of the user interface, changed on the start screen and used by the game screen.
 * They are kept in memory for as long as the application runs.
 */
public final class UiSettings {
    /** Whether a handover screen is shown between the turns, off by default. */
    private static final BooleanProperty HANDOVER_SCREEN_ENABLED = new SimpleBooleanProperty(false);

    private UiSettings() {
    }

    /**
     * Returns whether a handover screen in the color of the next player is shown
     * after a player finished their turn.
     *
     * @return property holding {@code true} if the handover screen is enabled
     */
    public static BooleanProperty handoverScreenEnabledProperty() {
        return HANDOVER_SCREEN_ENABLED;
    }
}
