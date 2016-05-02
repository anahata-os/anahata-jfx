package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.StringProperty;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javax.inject.Singleton;


/**
 * A CheckBox node model.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class TextNodeModel implements NodeModel<Text, StringProperty> {
    @Override
    public StringProperty getNodeModelValueProperty(Text node) {
        return node.textProperty();
    }
}
