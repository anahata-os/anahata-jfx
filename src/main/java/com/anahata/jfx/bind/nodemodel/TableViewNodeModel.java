package com.anahata.jfx.bind.nodemodel;

import javafx.beans.property.ObjectProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import javax.inject.Singleton;

/**
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Singleton
public class TableViewNodeModel implements NodeModel<TableView, ObjectProperty<ObservableList>> {
    public static final TableViewNodeModel INSTANCE = new TableViewNodeModel();
    
    @Override
    @SuppressWarnings("unchecked")
    public ObjectProperty<ObservableList> getNodeModelValueProperty(TableView node) {
        return node.itemsProperty();
    }
}
