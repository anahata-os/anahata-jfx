package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.ObjectProperty;
import javafx.scene.control.ComboBox;
import javax.inject.Singleton;

/**
 * A ComboBox node model.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class ComboBoxNodeModel implements NodeModel<ComboBox, ObjectProperty> {
    @Override
    public ObjectProperty getNodeModelValueProperty(ComboBox node) {
        return node.valueProperty();
    }
}
