/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.ObjectProperty;
import jfxtras.scene.control.CalendarTimeTextField;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class CalendarTimeTextFieldNodeModel implements NodeModel<CalendarTimeTextField, ObjectProperty> {

    @Override
    public ObjectProperty getNodeModelValueProperty(CalendarTimeTextField node) {
        return node.calendarProperty();
    }
}
