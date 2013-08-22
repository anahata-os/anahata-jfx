package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.StringProperty;
import javafx.scene.control.Hyperlink;
import javax.inject.Singleton;

/**
 * A Hyperlink node model.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class HyperlinkNodeModel implements NodeModel<Hyperlink, StringProperty> {
    public static final HyperlinkNodeModel INSTANCE = new HyperlinkNodeModel();
    
    @Override
    public StringProperty getNodeModelValueProperty(Hyperlink node) {
        return node.textProperty();
    }
}
