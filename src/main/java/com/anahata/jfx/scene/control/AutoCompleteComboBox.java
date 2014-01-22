/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.scene.control;

import com.anahata.jfx.internal.scene.control.skin.AutoCompleteComboBoxSkin;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SingleSelectionModel;
import javafx.util.Callback;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T> type of combo
 */
@Slf4j
public class AutoCompleteComboBox<T> extends ComboBoxBase<T> {

    // == CONSTRUCTORS ==========================================================================
    public AutoCompleteComboBox() {
        this(FXCollections.<T>observableArrayList());
    }

    public AutoCompleteComboBox(ObservableList<T> items) {
        getStyleClass().add(DEFAULT_STYLE_CLASS);
        setItems(items);

    }

    // == PROPERTIES ===========================================================================
    // == ITEMS
    private final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<ObservableList<T>>(this, "items") {
        @Override protected void invalidated() {
            // update items in skin (listView)
            if (getSkin() instanceof AutoCompleteComboBoxSkin) {
                AutoCompleteComboBoxSkin skin = (AutoCompleteComboBoxSkin)getSkin();
                skin.updateItems();
            }
        }
    };

    public final void setItems(ObservableList<T> value) {
        itemsProperty().set(value);
    }

    public final ObservableList<T> getItems() {
        return items.get();
    }

    public ObjectProperty<ObservableList<T>> itemsProperty() {
        return items;
    }

    // == CELL FACTORY
    private final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory
            = new SimpleObjectProperty<>(this, "cellFactory");

    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) {
        cellFactoryProperty().set(value);
    }

    public final Callback<ListView<T>, ListCell<T>> getCellFactory() {
        return cellFactoryProperty().get();
    }

    public ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() {
        return cellFactory;
    }

    // == VISIBLE ROW COUNT
    private final IntegerProperty visibleRowCount
            = new SimpleIntegerProperty(this, "visibleRowCount", 10);

    public final void setVisibleRowCount(int value) {
        visibleRowCount.set(value);
    }

    public final int getVisibleRowCount() {
        return visibleRowCount.get();
    }

    public final IntegerProperty visibleRowCountProperty() {
        return visibleRowCount;
    }

    // == HELPERS ==============================================================================
    // SELECTION MODEL IMPL FOR AUTO COMBO
    private static class AutoComboBoxSelectionModel<T> extends SingleSelectionModel<T> {

        private final AutoCompleteComboBox<T> combo;

        public AutoComboBoxSelectionModel(AutoCompleteComboBox<T> combo) {
            Validate.notNull(combo, "Combo cant be null.");
            this.combo = combo;

        }

        @Override
        protected T getModelItem(int index) {
            final ObservableList<T> items = combo.getItems();
            if (items == null) {
                return null;
            }
            // out of range
            if (index < 0 || index >= items.size()) {
                return null;
            }
            return items.get(index);
        }

        @Override
        protected int getItemCount() {
            final ObservableList<T> items = combo.getItems();
            return items == null ? 0 : items.size();
        }
    }

    // == STYLESHEETS ==========================================================================
    // pseudoclasses ??
    private static final String DEFAULT_STYLE_CLASS = "autocomplete-combo-box";

    @Override
    protected String getUserAgentStylesheet() {
        return "/com/anahata/jfx/internal/scene/control/" + getClass().getSimpleName() + ".css";
    }

}
