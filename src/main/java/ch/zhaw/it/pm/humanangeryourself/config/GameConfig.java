package ch.zhaw.it.pm.humanangeryourself.config;

import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable game settings that control the economy, rules, card limits and NPC shops.
 *
 * @param startMoney              money each player starts with; must be non-negative
 * @param debtLimit               maximum debt before a player is reset; must be non-negative
 * @param maxHandSize             maximum number of cards a player can hold; must be at least one
 * @param maxPropertiesPerQuarter maximum number of properties per board quarter; must be at least one
 * @param gambling                gambling settings; must not be {@code null}
 * @param cards                   card settings; must not be {@code null}
 * @param propertyPrices          purchase price and rent for every property size; must not be {@code null}, contain
 *                                {@code null} keys or values, and include every {@link PropertySize}
 * @param npcs                    NPC shops on the board; must not be {@code null} or contain {@code null} elements;
 *                                no two shops may use the same tile
 */
public record GameConfig(
        long startMoney,
        long debtLimit,
        int maxHandSize,
        int maxPropertiesPerQuarter,
        GamblingConfig gambling,
        CardConfig cards,
        Map<PropertySize, PropertyPrice> propertyPrices,
        List<NpcConfig> npcs
) {
    /**
     * Validates the configuration values and makes immutable copies of the supplied map and list.
     *
     * @param startMoney              money each player starts with; must be non-negative
     * @param debtLimit               maximum debt before a player is reset; must be non-negative
     * @param maxHandSize             maximum number of cards a player can hold; must be at least one
     * @param maxPropertiesPerQuarter maximum number of properties per board quarter; must be at least one
     * @param gambling                gambling settings; must not be {@code null}
     * @param cards                   card settings; must not be {@code null}
     * @param propertyPrices          purchase price and rent for every property size; must not be {@code null}, contain
     *                                {@code null} keys or values, and include every {@link PropertySize}
     * @param npcs                    NPC shops on the board; must not be {@code null} or contain {@code null} elements;
     *                                no two shops may use the same tile
     * @throws IllegalArgumentException if a required property size is missing or two NPCs use the same tile
     */
    public GameConfig {
        Objects.requireNonNull(gambling, "gambling must be present");
        Objects.requireNonNull(cards, "cards must be present");
        if (startMoney < 0 || debtLimit < 0 || maxHandSize < 1 || maxPropertiesPerQuarter < 1) {
            throw new IllegalArgumentException("GameConfig invalid");
        }
        propertyPrices = Map.copyOf(Objects.requireNonNull(propertyPrices, "propertyPrices must not be null"));
        for (PropertySize propertySize : PropertySize.values()) {
            if (!propertyPrices.containsKey(propertySize)) {
                throw new IllegalArgumentException("%s price not present".formatted(propertySize));
            }
        }
        npcs = List.copyOf(Objects.requireNonNull(npcs, "npcs must not be null"));
        if (npcs.stream().map(NpcConfig::tile).distinct().count() != npcs.size()) {
            throw new IllegalArgumentException("GameConfig invalid: two NPCs on the same tile");
        }
    }

    /**
     * Creates a configuration with the default values.
     *
     * @return a new {@code GameConfig} with default values.
     */
    public static GameConfig defaults() {
        Map<PropertySize, PropertyPrice> propertyPrices = Map.of(
                PropertySize.SMALL, new PropertyPrice(100_000, 3_000),
                PropertySize.MEDIUM, new PropertyPrice(200_000, 7_000),
                PropertySize.LARGE, new PropertyPrice(500_000, 20_000));

        return new GameConfig(100_000, 50_000, 10, 5,
                GamblingConfig.defaults(), CardConfig.defaults(), propertyPrices, NpcConfig.defaults());
    }
}
