/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.scene.control;

import com.anahata.jfx.internal.scene.control.skin.AutoCompleteComboBoxSkin;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SingleSelectionModel;
import javafx.util.Callback;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T> type of combo.
 *            TODO: fix selection model it should auto select first item in list view and show it in label
 *            TODO: fix value property maybe to setText of first item and select text part that is not typed
 *            TODO: add placeHolder node when there is no items in list, label -> no matches.
 *            TODO: fix focus so when combo is focuses move it to textField
 */
@Slf4j
public class AutoCompleteComboBox<T> extends ComboBoxBase<T> {

    // == LISTENERS
    private final InvalidationListener selectedItemListener = new InvalidationListener() {

        @Override
        public void invalidated(Observable o) {
            T item = getSelectionModel().getSelectedItem();
            updateValue(item);
        }
    };

    // == CONSTRUCTORS ==========================================================================
    public AutoCompleteComboBox() {
        this(FXCollections.<T>observableArrayList());
    }

    public AutoCompleteComboBox(ObservableList<T> items) {
        getStyleClass().add(DEFAULT_STYLE_CLASS);
        setItems(items);
        init();
    }

    // == PROPERTIES ===========================================================================
    //
    //<editor-fold defaultstate="collapsed" desc="ITEMS FX PROPERTY">
    // == ITEMS ================================================================================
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
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="CELL FACTORY FX PROPERTY">
    // == CELL FACTORY =======================================================================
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
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="DATA FILTER FX PROPERTY">
    // == FILTER PROPERTY ====================================================================
    private final ObjectProperty<DataFilter<T>> dataFilter
            = new SimpleObjectProperty<>(this, "filter");

    public final void setDataFilter(DataFilter<T> value) {
        dataFilterProperty().set(value);
    }

    public final DataFilter<T> getDataFilter() {
        return dataFilterProperty().get();
    }

    public ObjectProperty<DataFilter<T>> dataFilterProperty() {
        return dataFilter;
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="VISIBLE ROW COUNT">
    // == VISIBLE ROW COUNT ==================================================================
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
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="PLACEHOLDER FX PROPERTY">
    // == PLACEHOLDER
    private ObjectProperty<Node> placeholder;

    public final ObjectProperty<Node> placeholderProperty() {
        if (placeholder == null) {
            placeholder = new SimpleObjectProperty<>(this, "placeholder");
        }
        return placeholder;
    }

    public final void setPlaceholder(Node node) {
        placeholderProperty().set(node);
    }

    public final Node getPlaceholder() {
        return placeholder == null ? null : placeholder.get();
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="SELECTION MODEL FX PROPERTY">
    // == SELECTION MODEL
    private final ObjectProperty<SingleSelectionModel<T>> selectionModel = new SimpleObjectProperty<SingleSelectionModel<T>>() {

        @Override
        protected void invalidated() {
            super.invalidated(); //To change body of generated methods, choose Tools | Templates.
            SingleSelectionModel<T> sm = get();
            if (sm != null) {
                log.debug("selectionModel set= {}", sm);
                sm.selectedItemProperty().addListener(selectedItemListener);
            }
        }
    };

    public final ObjectProperty<SingleSelectionModel<T>> selectionModelProperty() {
        return selectionModel;
    }

    public final SingleSelectionModel<T> getSelectionModel() {
        return selectionModel.get();
    }

    public final void setSelectionModel(SingleSelectionModel<T> value) {
        selectionModel.set(value);
    }
    //</editor-fold>

    // == PROMPT TEXT
    // == PRIVATE METHODS ========================================================================
    private void init() {
        setDataFilter(new DefaultDataFilter());
        setSelectionModel(new AutoComboBoxSelectionModel<>(this));
    }

    private void updateValue(T item) {
        log.debug("updateValue= {}", item);
        setValue(item); // check if bound it could throw ex
    }

    // == HELPERS ==============================================================================
    //    
    // == SELECTION MODEL IMPL FOR AUTO COMBO ==================================================
    private static class AutoComboBoxSelectionModel<T> extends SingleSelectionModel<T> {

        private final AutoCompleteComboBox<T> combo;

        public AutoComboBoxSelectionModel(AutoCompleteComboBox<T> combo) {
            Validate.notNull(combo, "Combo cant be null.");
            this.combo = combo;

            selectedIndexProperty().addListener(new InvalidationListener() {

                @Override
                public void invalidated(Observable o) {
                    setSelectedItem(getModelItem(getSelectedIndex()));
                }
            });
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

    // == DATA FORMATTER
    public static interface DataFilter<T> {
        boolean matches(T item, String text);
    }

    // == DEFAULT DATA FORMATTER FOR COMBO
    private static class DefaultDataFilter<T> implements DataFilter<T> {

        @Override
        public boolean matches(T item, String text) {
            return StringUtils.startsWithIgnoreCase(item.toString(), text);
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
