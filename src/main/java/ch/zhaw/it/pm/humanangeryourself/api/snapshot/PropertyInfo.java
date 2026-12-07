package ch.zhaw.it.pm.humanangeryourself.api.snapshot;

import ch.zhaw.it.pm.humanangeryourself.api.PlayerColor;
import ch.zhaw.it.pm.humanangeryourself.api.PropertySize;

import java.util.Objects;

/**
 * Information about a property.
 *
 * @param tile  where the property is located
 * @param owner who owns the property; must not be {@code null}
 * @param size  size of this property (determines price and rent); must not be {@code null}
 */
public record PropertyInfo(
        int tile,
        PlayerColor owner,
        PropertySize size
) {
    /**
     * Creates information about a property.
     *
     * @param tile  where the property is located
     * @param owner who owns the property; must not be {@code null}
     * @param size  size of this property (determines price and rent); must not be {@code null}
     */
    public PropertyInfo {
        Objects.requireNonNull(owner, "owner must not be null");
        Objects.requireNonNull(size, "size must not be null");
    }
}
