package com.anahata.jfx.bind.nodemodel;

import com.anahata.jfx.scene.control.AutoCompleteComboBoxOld;
import javafx.beans.property.ObjectProperty;
import javax.inject.Singleton;

/**
 * A ComboBox node model.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class AutoCompleteComboBoxNodeModelOld implements NodeModel<AutoCompleteComboBoxOld, ObjectProperty> {
    @Override
    public ObjectProperty getNodeModelValueProperty(AutoCompleteComboBoxOld node) {
        return node.valueProperty();
    }
}
