package com.anahata.jfx;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.ObjectExpression;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Extension to JavaFX Bindings class
 *
 * @author Pablo Rodriguez Pina <pablo@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AnahataBindings {
    public static BooleanBinding in(ObjectExpression oe, Object... values) {

        BooleanBinding ret = null;
        for (Object value : values) {
            if (ret == null) {
                ret = oe.isEqualTo(value);
            } else {
                ret = ret.or(ret);
            }
        }

        return ret;
    }
}
