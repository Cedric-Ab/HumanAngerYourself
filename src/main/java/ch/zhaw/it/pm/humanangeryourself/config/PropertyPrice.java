package ch.zhaw.it.pm.humanangeryourself.config;

/**
 * Purchase price and rent of a property of one size.
 *
 * @param price cost to buy the property; must be non-negative
 * @param rent  amount another player pays when landing on the property; must be non-negative
 */
public record PropertyPrice(long price, long rent) {

    /**
     * Creates a property price and rent configuration.
     *
     * @param price cost to buy the property; must be non-negative
     * @param rent  amount another player pays when landing on the property; must be non-negative
     */
    public PropertyPrice {
        if (price < 0 || rent < 0) {
            throw new IllegalArgumentException("Invalid PropertyPrice");
        }
    }
}
