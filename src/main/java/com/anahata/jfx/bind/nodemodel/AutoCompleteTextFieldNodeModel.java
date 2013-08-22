package com.anahata.jfx.bind.nodemodel;

import com.anahata.jfx.scene.control.AutoCompleteTextField;
import javafx.beans.property.ObjectProperty;

/**
 * Node model for an AutoCompleteTextField control.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class AutoCompleteTextFieldNodeModel implements NodeModel<AutoCompleteTextField, ObjectProperty> {
    public static final AutoCompleteTextFieldNodeModel INSTANCE = new AutoCompleteTextFieldNodeModel();
    
    @Override
    public ObjectProperty getNodeModelValueProperty(AutoCompleteTextField node) {
        return node.valueProperty();
    }
}
