package ch.zhaw.it.pm.humanangeryourself.config;

import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Defines immutable settings for a game.
 *
 * @param startMoney              money each player starts with; must be non-negative
 * @param debtLimit               maximum debt before a player is reset; must be non-negative
 * @param maxPropertiesPerQuarter maximum number of properties per board quarter; must be at least one
 * @param gambling                gambling settings; must not be {@code null}
 * @param cards                   card settings; must not be {@code null}
 * @param bankruptcy              bankruptcy settings; must not be {@code null}
 * @param propertyPrices          purchase price and rent for every property size; must not be {@code null}; must not
 *                                contain {@code null} keys or values; must include every {@link PropertySize}
 * @param npcs                    NPC shops on the board; must not be {@code null}; must not contain {@code null}
 *                                elements; no two shops may use the same tile
 */
public record GameConfig(
        long startMoney,
        long debtLimit,
        int maxPropertiesPerQuarter,
        GamblingConfig gambling,
        CardConfig cards,
        BankruptcyConfig bankruptcy,
        Map<PropertySize, PropertySizeConfiguration> propertyPrices,
        List<NpcConfig> npcs
) {
    /**
     * Validates the configuration values and stores immutable copies of the supplied map and list.
     *
     * @param startMoney              money each player starts with; must be non-negative
     * @param debtLimit               maximum debt before a player is reset; must be non-negative
     * @param maxPropertiesPerQuarter maximum number of properties per board quarter; must be at least one
     * @param gambling                gambling settings; must not be {@code null}
     * @param cards                   card settings; must not be {@code null}
     * @param bankruptcy              bankruptcy settings; must not be {@code null}
     * @param propertyPrices          purchase price and rent for every property size; must not be {@code null}; must not
     *                                contain {@code null} keys or values; must include every {@link PropertySize}
     * @param npcs                    NPC shops on the board; must not be {@code null}; must not contain {@code null}
     *                                elements; no two shops may use the same tile
     */
    public GameConfig {
        Objects.requireNonNull(gambling, "gambling must be present");
        Objects.requireNonNull(cards, "cards must be present");
        Objects.requireNonNull(bankruptcy, "bankruptcy must be present");
        if (startMoney < 0 || debtLimit < 0 || maxPropertiesPerQuarter < 1) {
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
     * @return a new {@code GameConfig} with default values
     */
    public static GameConfig defaults() {
        Map<PropertySize, PropertySizeConfiguration> propertyPrices = Map.of(
                PropertySize.SMALL, new PropertySizeConfiguration(50_000, 10_000),
                PropertySize.MEDIUM, new PropertySizeConfiguration(100_000, 25_000),
                PropertySize.LARGE, new PropertySizeConfiguration(300_000, 100_000));

        return new GameConfig(100_000, 200_000, 5,
                GamblingConfig.defaults(), CardConfig.defaults(), BankruptcyConfig.defaults(),
                propertyPrices, NpcConfig.defaults());
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given debt limit.
     *
     * @param debtLimit the new debt limit; must be non-negative
     * @return a new {@code GameConfig} with the same values as this one, but with the given debt limit
     */
    public GameConfig withDebtLimit(long debtLimit) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given card configuration.
     *
     * @param cards the new card configuration; must not be {@code null}
     * @return a new {@code GameConfig} with the same values as this one, but with the given card configuration
     */
    public GameConfig withCardConfig(CardConfig cards) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given bankruptcy configuration.
     *
     * @param bankruptcy the new bankruptcy configuration; must not be {@code null}
     * @return a new {@code GameConfig} with the same values as this one, but with the given bankruptcy configuration
     */
    public GameConfig withBankruptcyConfig(BankruptcyConfig bankruptcy) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given property prices.
     *
     * @param propertyPrices the new property prices; must not be {@code null}; must not contain {@code null} keys or
     *                      values; must include every {@link PropertySize}
     * @return a new {@code GameConfig} with the same values as this one, but with the given property prices
     */
    public GameConfig withPropertyPrices(Map<PropertySize, PropertySizeConfiguration> propertyPrices) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given NPCs.
     *
     * @param npcs the new NPCs; must not be {@code null}; must not contain {@code null} elements; no two NPCs may use
     *             the same tile
     * @return a new {@code GameConfig} with the same values as this one, but with the given NPCs
     */
    public GameConfig withNpcs(List<NpcConfig> npcs) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }
}
