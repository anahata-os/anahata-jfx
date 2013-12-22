package com.anahata.jfx.bind.nodemodel;

import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import javafx.beans.property.ObjectProperty;
import javax.inject.Singleton;

/**
 * A ComboBox node model.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class AutoCompleteComboBoxNodeModel implements NodeModel<AutoCompleteComboBox, ObjectProperty> {
    @Override
    public ObjectProperty getNodeModelValueProperty(AutoCompleteComboBox node) {
        return node.valueProperty();
    }
}
