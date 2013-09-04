package com.anahata.jfx;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.ObjectExpression;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.Validate;

/**
 * Extension to JavaFX Bindings class
 *
 * @author Pablo Rodriguez Pina <pablo@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AnahataBindings {
    public static BooleanBinding in(ObjectExpression oe, Object... values) {
        Validate.notNull(oe, "oe is required");
        Validate.notNull(values, "values is required");
        Validate.notEmpty(values, "at least one value is required");
        BooleanBinding ret = null;
        for (Object value : values) {
            if (ret == null) {
                ret = oe.isEqualTo(value);
            } else {
                ret = ret.or(oe.isEqualTo(value));
            }
        }

        return ret;
    }
}
