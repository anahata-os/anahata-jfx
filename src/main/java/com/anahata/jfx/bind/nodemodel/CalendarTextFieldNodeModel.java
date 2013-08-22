package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.ObjectProperty;
import javax.inject.Singleton;
import jfxtras.labs.scene.control.CalendarTextField;

/**
 * NodeModel for JFXtras CalendarTextField component.
 * 
 * @author Pablo Rodriguez Pina <pablo@anahata-it.com.au>
 */
@Singleton
public class CalendarTextFieldNodeModel implements NodeModel<CalendarTextField, ObjectProperty> {
    public static final CalendarTextFieldNodeModel INSTANCE = new CalendarTextFieldNodeModel();
    
    @Override
    public ObjectProperty getNodeModelValueProperty(CalendarTextField node) {        
        return node.valueProperty();
    }
}
