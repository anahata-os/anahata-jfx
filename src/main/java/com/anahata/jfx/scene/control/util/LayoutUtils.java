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
     * Set the preferred, minimum and maximum width of a control.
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
     * Set the preferred, minimum and maximum height of a control.
     * 
     * @param control The control.
     * @param heights The preferred height, with optional min / max afterwards. If min or max are omitted, they default
     *                to USE_PREF_SIZE.
     */
    public static void setHeight(Control control, double... heights) {
        Validate.notNull(heights);
        Validate.isTrue(heights.length >= 1, "Require at least one height");
        Validate.isTrue(heights.length <= 3, "Require no more than three heights");
        control.setPrefHeight(heights[0]);
        control.setMinHeight(heights.length >= 2 ? heights[1] : USE_PREF_SIZE);
        control.setMaxHeight(heights.length >= 3 ? heights[2] : USE_PREF_SIZE);
    }
    
    /**
     * Set the preferred, minimum and maximum width of a region.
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
