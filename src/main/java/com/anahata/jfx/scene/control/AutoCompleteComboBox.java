/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.scene.control;

import com.anahata.jfx.bind.nodemodel.NodeModel;
import com.anahata.jfx.internal.scene.control.skin.AutoCompleteComboBoxSkin;
import com.anahata.util.formatting.Displayable;
import javafx.beans.DefaultProperty;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.util.Callback;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 *
 * @param <T> type of combo.
 *            LATER TODO: add placeHolder node when there is no items in list, label -> no matches.
 *            DONE! TODO: fix focus so when combo is focuses move it to textField
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
@Slf4j
@DefaultProperty(value = "items")
public class AutoCompleteComboBox<T> extends ComboBoxBase<T> implements NodeModel<AutoCompleteComboBox, Property> {
    //== constants ====================================================================================================

    private static final String DEFAULT_STYLE_CLASS = "autocomplete-combo-box";

    //== properties ===================================================================================================
    private final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<ObservableList<T>>(this, "items") {
        @Override
        protected void invalidated() {
            // update items in skin (listView)
            if (getSkin() instanceof AutoCompleteComboBoxSkin) {
                AutoCompleteComboBoxSkin skin = (AutoCompleteComboBoxSkin)getSkin();
                skin.updateItems();
            }
        }
    };

    private final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory = new SimpleObjectProperty<>(this,
                                                                                                              "cellFactory");

    private final ObjectProperty<DataFilter<T>> dataFilter = new SimpleObjectProperty<>(this, "filter");

    private final IntegerProperty visibleRowCount = new SimpleIntegerProperty(this, "visibleRowCount", 10);

    private ObjectProperty<Node> placeholder;

    private final ObjectProperty<SingleSelectionModel<T>> selectionModel = new SimpleObjectProperty<SingleSelectionModel<T>>() {
        @Override
        protected void invalidated() {
            super.invalidated();
            SingleSelectionModel<T> sm = get();

            if (sm != null) {
                sm.selectedItemProperty().addListener(selectedItemListener);
            }
        }
    };

    private DoubleProperty prefListViewWidth;

    //== controls =====================================================================================================
    // used by binder try fake focus later.
    private TextField textField;

    private ReadOnlyObjectWrapper<TextInputControl> editor;

    //== attributes ===================================================================================================
    private boolean block = false;

    //== listeners ====================================================================================================
    private final InvalidationListener selectedItemListener = new InvalidationListener() {
        @Override
        public void invalidated(Observable o) {
            log.trace("invalidated");
            T item = getSelectionModel().getSelectedItem();
            updateValue(item);
        }
    };

    //== init =========================================================================================================
    public AutoCompleteComboBox() {
        this(FXCollections.<T>observableArrayList());
    }

    public AutoCompleteComboBox(ObservableList<T> items) {
        getStyleClass().add(DEFAULT_STYLE_CLASS);
        setItems(items);
        setEditable(true);
        init();
        initListeners();
    }

    @SuppressWarnings("unchecked")
    private void init() {
        setDataFilter(new DefaultDataFilter());
        setSelectionModel(new AutoComboBoxSelectionModel<>(this));
    }

    private void initListeners() {
        valueProperty().addListener(new ChangeListener<T>() {
            @Override
            public void changed(ObservableValue<? extends T> ov, T oldValue, T newValue) {
                log.trace("valueChanged oldValue={} newValue={}", oldValue, newValue);

                if (getItems() == null) {
                    return;
                }

                SelectionModel<T> sm = getSelectionModel();
                int index = getItems().indexOf(newValue);
                log.trace("index= {}", index);

                if (index != -1) {
                    sm.select(index);
                }
            }
        });
    }

    //== public methods ===============================================================================================
    public final void setItems(ObservableList<T> value) {
        itemsProperty().set(value);
    }

    public final ObservableList<T> getItems() {
        return items.get();
    }

    public ObjectProperty<ObservableList<T>> itemsProperty() {
        return items;
    }

    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) {
        cellFactoryProperty().set(value);
    }

    public final Callback<ListView<T>, ListCell<T>> getCellFactory() {
        return cellFactoryProperty().get();
    }

    public ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() {
        return cellFactory;
    }

    public final void setDataFilter(DataFilter<T> value) {
        dataFilterProperty().set(value);
    }

    public final DataFilter<T> getDataFilter() {
        return dataFilterProperty().get();
    }

    public ObjectProperty<DataFilter<T>> dataFilterProperty() {
        return dataFilter;
    }

    public final void setVisibleRowCount(int value) {
        visibleRowCount.set(value);
    }

    public final int getVisibleRowCount() {
        return visibleRowCount.get();
    }

    public final IntegerProperty visibleRowCountProperty() {
        return visibleRowCount;
    }

    /**
     * Placeholder for popup if no items in list.
     * NOTE: Currently not used we may implement it later if there will be need for it.
     *
     * @return placeholder property.
     */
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

    public final ObjectProperty<SingleSelectionModel<T>> selectionModelProperty() {
        return selectionModel;
    }

    public final SingleSelectionModel<T> getSelectionModel() {
        return selectionModel.get();
    }

    public final void setSelectionModel(SingleSelectionModel<T> value) {
        selectionModel.set(value);
    }

    public final void clearSelection() {
        log.trace("clearSelection");
        block = true;
        selectionModel.get().clearSelection();
        block = false;
    }

    public final DoubleProperty prefListViewWidthProperty() {
        if (prefListViewWidth == null) {
            prefListViewWidth = new SimpleDoubleProperty(this, "prefListViewWidth");
        }
        return prefListViewWidth;
    }

    public final double getPrefListViewWidth() {
        return prefListViewWidth == null ? -1.0d : prefListViewWidth.get();
    }

    public final void setPrefListViewWidth(double value) {
        prefListViewWidthProperty().set(value);
    }

    public final TextInputControl getEditor() {
        return editorProperty().get();
    }

    public final void setEditor(TextInputControl tic) {
        editorProperty();
        editor.set(tic);
    }

    public final ReadOnlyObjectProperty<TextInputControl> editorProperty() {
        if (editor == null) {
            editor = new ReadOnlyObjectWrapper<>(this, "editor");
            textField = new AutoCompleteComboBoxSkin.FakeFocusTextField();
            editor.set(textField);
        }
        return editor.getReadOnlyProperty();
    }

    @Override
    public Property getNodeModelValueProperty(AutoCompleteComboBox node) {
        return valueProperty();
    }

    //== protected methods ============================================================================================
    @Override
    protected String getUserAgentStylesheet() {
        return "/com/anahata/jfx/internal/scene/control/" + getClass().getSimpleName() + ".css";
    }

    //== private methods ==============================================================================================
    private void updateValue(T item) {
        log.trace("combo updateValue={}", item);
        setValue(item); // check if bound it could throw ex
    }

    //== selection model ==============================================================================================
    private class AutoComboBoxSelectionModel<T> extends SingleSelectionModel<T> {
        private final AutoCompleteComboBox<T> combo;

        public AutoComboBoxSelectionModel(AutoCompleteComboBox<T> combo) {
            Validate.notNull(combo, "Combo cant be null.");
            this.combo = combo;

            selectedIndexProperty().addListener(new InvalidationListener() {
                @Override
                public void invalidated(Observable o) {
                    log.trace("selectedIndex invalidated");

                    if (!block) {
                        setSelectedItem(getModelItem(getSelectedIndex()));
                    }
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

    //== data filter interface ========================================================================================
    public static interface DataFilter<T> {
        /**
         * Checks if item matches string entered into auto complete combo.
         *
         * @param item item that is iterated.
         * @param text text from text field.
         * @return true if matches false otherwise.
         */
        boolean matches(T item, String text);
    }

    //== default data filter ==========================================================================================
    private static class DefaultDataFilter<T> implements DataFilter<T> {
        @Override
        public boolean matches(T item, String text) {
            boolean match = false;
            if (item != null) {
                if (item instanceof Displayable) {
                    log.trace("DefaultDataFilter filtering displayable={}", item);
                    Displayable displayable = (Displayable)item;
                    match = StringUtils.containsIgnoreCase(displayable.getDisplayValue(), text);
                } else {
                    log.trace("DefaultDataFilter filtering instance={}", item);
                    match = StringUtils.containsIgnoreCase(item.toString(), text);
                }
            }
            return match;
        }
    }

    //== default data filter ==========================================================================================
    /**
     * Creates new AutoCompleteComboBox with TextArea as editor.
     * @param <T> Type of combo.
     * @return new auto combo.
     */
    public static <T> AutoCompleteComboBox<T> withTextArea() {
        log.debug("creating with text area.");
        AutoCompleteComboBox<T> combo = new AutoCompleteComboBox<>();
        TextArea textArea = new TextArea();
        textArea.setWrapText(true);
        combo.setEditor(textArea);
        return combo;
    }
    
    /**
     * Creates new AutoCompleteComboBox with TextArea as editor.
     * @param <T> Type of combo.
     * @param combo combo
     */
    public static<T> void withTextAreaEditor(AutoCompleteComboBox<T> combo) {
        log.trace("creating with text area Editor.");        
        TextArea textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.getStyleClass().add("combo-editor");        
        combo.setEditor(textArea);
    }
    
}
