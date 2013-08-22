package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.Property;

/**
 * A node model of a JavaFX property.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class PropertyNodeModel implements NodeModel<Property, Property> {
    public static final PropertyNodeModel INSTANCE = new PropertyNodeModel();
    
    @Override
    public Property getNodeModelValueProperty(Property node) {
        return node;
    }
}
