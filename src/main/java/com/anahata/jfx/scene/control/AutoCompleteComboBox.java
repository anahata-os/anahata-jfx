/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.scene.control;

import com.anahata.jfx.internal.scene.control.skin.AutoCompleteComboBoxSkin;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.SingleSelectionModel;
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

    }

    // == PROPERTIES ===========================================================================
    private final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<ObservableList<T>>(this, "items") {
        @Override protected void invalidated() {
            // update items in skin (listView)
            if (getSkin() != null) {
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
