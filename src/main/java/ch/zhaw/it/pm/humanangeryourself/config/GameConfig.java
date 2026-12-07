package ch.zhaw.it.pm.humanangeryourself.config;

import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable game settings for the game.
 *
 * @param startMoney              money each player starts with
 * @param debtLimit               maximum debt before a player is reset
 * @param maxPropertiesPerQuarter maximum number of properties per board quarter
 * @param gambling                gambling settings
 * @param cards                   ActionCard settings
 * @param bankruptcy              bankruptcy settings
 * @param propertyPrices          purchase price and rent for each size of property
 * @param npcs                    NPC shops on the board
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
     * Validates the configuration values.
     *
     * @throws IllegalArgumentException if a value is negative or a limit is below 1
     */
    public GameConfig {
        Objects.requireNonNull(gambling, "gambling must be present");
        Objects.requireNonNull(cards, "cards must be present");
        Objects.requireNonNull(bankruptcy, "bankruptcy must be present");
        if (startMoney < 0 || debtLimit < 0 || maxPropertiesPerQuarter < 1) {
            throw new IllegalArgumentException("GameConfig invalid");
        }
        for (PropertySize propertySize : PropertySize.values()) {
            if (!propertyPrices.containsKey(propertySize)) {
                throw new IllegalArgumentException("%s price not present".formatted(propertySize));
            }
        }
        propertyPrices = Map.copyOf(propertyPrices);
        if (npcs.stream().map(NpcConfig::tile).distinct().count() != npcs.size()) {
            throw new IllegalArgumentException("GameConfig invalid: two NPCs on the same tile");
        }
        npcs = List.copyOf(npcs);
    }

    /**
     * Creates a configuration with the default values.
     *
     * @return a new {@code GameConfig} with default values.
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
     * @param debtLimit the new debt limit
     * @return a new {@code GameConfig} with the same values as this one, but with the given debt limit
     */
    public GameConfig withDebtLimit(long debtLimit) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given card configuration.
     *
     * @param cards the new card configuration
     * @return a new {@code GameConfig} with the same values as this one, but with the given card configuration
     */
    public GameConfig withCardConfig(CardConfig cards) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given bankruptcy configuration.
     *
     * @param bankruptcy the new bankruptcy configuration
     * @return a new {@code GameConfig} with the same values as this one, but with the given bankruptcy configuration
     */
    public GameConfig withBankruptcyConfig(BankruptcyConfig bankruptcy) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given property prices.
     *
     * @param propertyPrices the new property prices
     * @return a new {@code GameConfig} with the same values as this one, but with the given property prices
     */
    public GameConfig withPropertyPrices(Map<PropertySize, PropertySizeConfiguration> propertyPrices) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }

    /**
     * Creates a new configuration with the same values as this one, but with the given NPCs.
     *
     * @param npcs the new NPCs
     * @return a new {@code GameConfig} with the same values as this one, but with the given NPCs
     */
    public GameConfig withNpcs(List<NpcConfig> npcs) {
        return new GameConfig(startMoney, debtLimit, maxPropertiesPerQuarter,
                gambling, cards, bankruptcy, propertyPrices, npcs);
    }
}
