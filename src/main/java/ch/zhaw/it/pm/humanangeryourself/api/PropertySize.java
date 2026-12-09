package ch.zhaw.it.pm.humanangeryourself.api;

import ch.zhaw.it.pm.humanangeryourself.config.PropertySizeConfiguration;

/**
 * Represents the size of a property.
 * <p>
 * The size determines its price and rent, see {@link PropertySizeConfiguration}.
 */
public enum PropertySize {
    /** A small property. */
    SMALL,

    /** A medium-sized property. */
    MEDIUM,

    /** A large property. */
    LARGE
}
