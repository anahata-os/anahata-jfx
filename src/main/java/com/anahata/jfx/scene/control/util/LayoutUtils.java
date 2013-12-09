package com.anahata.jfx.scene.control.util;

import javafx.scene.control.Control;
import javafx.scene.layout.Region;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.Validate;
import static javafx.scene.control.Control.*;

/**
 * Utilities for JavaFX controls.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LayoutUtils {
    /**
     * Set the preferred, minimum and maximum widths of a control.
     * 
     * @param control The control.
     * @param widths  The preferred width, with optional min / max afterwards. If min or max are omitted, they default
     *                to USE_PREF_SIZE.
     */
    public static void setWidth(Control control, double... widths) {
        Validate.notNull(widths);
        Validate.isTrue(widths.length >= 1, "Require at least one width");
        Validate.isTrue(widths.length <= 3, "Require no more than three widths");
        control.setPrefWidth(widths[0]);
        control.setMinWidth(widths.length >= 2 ? widths[1] : USE_PREF_SIZE);
        control.setMaxWidth(widths.length >= 3 ? widths[2] : USE_PREF_SIZE);
    }
    
    /**
     * Set the preferred, minimum and maximum widths of a region.
     * 
     * @param region  The region.
     * @param widths  The preferred width, with optional min / max afterwards. If min or max are omitted, they default
     *                to USE_PREF_SIZE.
     */
    public static void setWidth(Region region, double... widths) {
        Validate.notNull(widths);
        Validate.isTrue(widths.length >= 1, "Require at least one width");
        Validate.isTrue(widths.length <= 3, "Require no more than three widths");
        region.setPrefWidth(widths[0]);
        region.setMinWidth(widths.length >= 2 ? widths[1] : USE_PREF_SIZE);
        region.setMaxWidth(widths.length >= 3 ? widths[2] : USE_PREF_SIZE);
    }
}
