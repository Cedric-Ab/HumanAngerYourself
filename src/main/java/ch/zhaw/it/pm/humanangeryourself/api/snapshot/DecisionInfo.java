package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.action.Action;

import java.util.List;
import java.util.Objects;

/**
 * Information about which actions the decider can take.
 *
 * @param decider          the player who has to decide; must not be {@code null}
 * @param availableActions unmodifiable copy of the actions the player can take; must not be {@code null}; must not
 *                         contain {@code null} elements
 */
public record DecisionInfo(
        PlayerColor decider,
        List<? extends Action> availableActions
) {
    /**
     * Creates a new instance of DecisionInfo.
     *
     * @param decider          the player who has to decide; must not be {@code null}
     * @param availableActions actions the player can take; must not be {@code null}; must not contain {@code null}
     *                         elements; stored as an unmodifiable copy
     */
    public DecisionInfo {
        Objects.requireNonNull(decider, "decider must not be null");
        availableActions = List.copyOf(Objects.requireNonNull(availableActions, "availableActions must not be null"));
    }
}
