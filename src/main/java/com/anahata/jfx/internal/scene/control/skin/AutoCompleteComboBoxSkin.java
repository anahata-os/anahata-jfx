/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.AutoCompleteComboBoxBehavior;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.Utils;
import com.sun.javafx.scene.control.skin.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.geometry.HPos;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * TODO: filter in background??
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T> type of combo.
 */
@Slf4j
public class AutoCompleteComboBoxSkin<T> extends ComboBoxPopupControl<T> {
    //== constants ====================================================================================================

    private static final String ITEMS_PROP_NAME = "ITEMS";

    private static final String VISIBLE_ROW_COUNT_PROP_NAME = "VISIBLE_ROW_COUNT";

    private static final String CELL_FACTORY_PROP_NAME = "CELL_FACTORY";

    private static final String VALUE_PROP_NAME = "VALUE";

    private static final String SHOWING_PROP_NAME = "SHOWING";

    private static final String PROMPT_TEXT_PROP_NAME = "PROMPT_TEXT";

    private static final String EDITOR_PROP_NAME = "EDITOR";
    
    private static final String BUTTON_CELL = "BUTTON_CELL";

    //== attributes ===================================================================================================
    private final AutoCompleteComboBox<T> combo;

    private ObservableList<T> comboBoxItems;

    // textfield
    private TextInputControl textInputControl;

    private Callback<ListView<T>, ListCell<T>> cellFactory;

    // listview for popup
    private ListView<T> listView;

    // items that go to listView
    private ObservableList<T> listViewItems;

    private boolean settingText = false;

    // fake focus for combo so binder can use it.
    private boolean wasComboFocused = false;

    //== init =========================================================================================================
    public AutoCompleteComboBoxSkin(AutoCompleteComboBox<T> combo) {
        super(combo, new AutoCompleteComboBoxBehavior<>(combo));
        this.combo = combo;
        init();
        initListeners();
    }

    private void init() {
//        setMode(ComboBoxMode.SPLITBUTTON);
        listView = createListView();
        textInputControl = createTextInputControl();

        getChildren().add(textInputControl);

        listView.setManaged(false);
        getChildren().add(listView);
        // update items
        updateItems();
        // update cell factory
        updateCellFactory();
        // update textField        
        updateDisplayValue();
        
//        updateButtonCell();
        // update value        
        updateValue();
    }

    private void initListeners() {        
        registerChangeListener(combo.itemsProperty(), ITEMS_PROP_NAME);
        registerChangeListener(combo.showingProperty(), SHOWING_PROP_NAME);
        registerChangeListener(combo.visibleRowCountProperty(), VISIBLE_ROW_COUNT_PROP_NAME);
        registerChangeListener(combo.cellFactoryProperty(), CELL_FACTORY_PROP_NAME);
        registerChangeListener(combo.valueProperty(), VALUE_PROP_NAME);
        registerChangeListener(combo.editorProperty(), EDITOR_PROP_NAME);

        // focus listener
        combo.focusedProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> ov, Boolean oldFocus, Boolean newFocus) {
                log.trace("newFocus={}", newFocus);
                log.trace("showing= {}", combo.isShowing());
                wasComboFocused = true;
                if (textInputControl instanceof FakeFocusTextField) {
//                    ((FakeFocusTextField)textInputControl).setFakeFocus(newFocus);
                }
//                textInputControl.home();
            }
        });

        // showing listener
        combo.showingProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable o) {
                log.debug("combo.isShowing= {}", combo.isShowing());
                if (combo.isShowing()) {
                    // when showing request focus on listView so that arrows up/down work
                    listView.requestFocus();                    
                } 
            }
        });

        // key event filter for combo
        combo.addEventFilter(KeyEvent.ANY, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent keyEvent) {
                log.trace("keyCode={} target={} source={}", keyEvent.getCode(), keyEvent.getTarget(),
                          keyEvent.getSource());

                // if typing on textfield or pressing enter return                
                if (keyEvent.getTarget().equals(textInputControl)) {
                    if (keyEvent.getCode() == KeyCode.ESCAPE && combo.isShowing()) {
                        updateValue(); // will reset to old one
                        combo.hide();
                        keyEvent.consume();
                    }
                } else if (keyEvent.getCode() == KeyCode.ENTER) {
                    select();
                    keyEvent.consume();
                } else if (keyEvent.getCode() == KeyCode.F4) { // this is ok to bubble
//                    if (combo.isShowing()) {
//                        combo.hide();
//                    } else {
//                        combo.show();
//                    }
//                    keyEvent.consume();
                } else if (keyEvent.getCode() == KeyCode.F10) {
                    // consume these 2 cuz event is fired to parent then we refire it to textfield                                        
                    combo.hide();
                    keyEvent.consume();
                } else if (keyEvent.getCode() == KeyCode.ESCAPE) {
                    // on escape reset value to old one
                    log.trace("resetting value");
                    if (combo.isShowing()) {
                        updateValue(); // will reset to old one
                        combo.hide();
                    }
                    keyEvent.consume();
                } else {
                    // if typing on combo textfield does not recieve events so re-fire it to textfield
                    Event eventCopy = keyEvent.copyFor(textInputControl, textInputControl);
                    log.trace("firing event on textField={}", eventCopy);
                    textInputControl.fireEvent(eventCopy);
                    keyEvent.consume();
                }

            }
        });
    }

    //== private methods ==============================================================================================
    private void updateDisplayValue() {
        // fix for initial value is not shown
        // show/hide so listview is updated try to find better way then this
        combo.show();
        combo.hide();        

        T item = combo.getValue();
        int index = listView.getItems().indexOf(item);
        log.trace("updateDisplay- item= {}, index= {}", item, index);
    }

    private ListView<T> createListView() {
        listView = new ComboListViewHelper<>();

        listView.focusedProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable o) {
                log.trace("listView focused- {}", listView.isFocused());
            }
        });                

        listView.addEventFilter(MouseEvent.MOUSE_RELEASED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                EventTarget target = t.getTarget();
                log.trace("mouse released target= {}, parentInst= {}", target, (target instanceof Parent));
                // dont hide if we clicked on scrollBar
                if (target instanceof Parent) {
                    List<String> styleClass = ((Parent)target).getStyleClass();
//                    log.trace("styleclasses= {}", styleClass);
                    if (styleClass.contains("thumb")
                            || styleClass.contains("track")
                            || styleClass.contains("decrement-arrow")
                            || styleClass.contains("increment-arrow")) {
                        // return if clicked on any scroll-bar child, dont hide
                        return;
                    }
                }
                select();
                combo.hide();
            }
        });

        listView.setFocusTraversable(false);
        return listView;
    }

    private void select() {
        ((AutoCompleteComboBoxBehavior)getBehavior()).select();        
    }

    private void updateVisibleRowCount() {
        if (listView != null) {
            listView.setPrefHeight(computeListViewPrefHeight(listView, combo.getVisibleRowCount()));
        }
    }

    private void updateCellFactory() {
        Callback<ListView<T>, ListCell<T>> cf = combo.getCellFactory();
        // use default if cf is null
        cellFactory = cf != null ? cf : getDefaultCellFactory();
        listView.setCellFactory(cellFactory);
    }
        
    private void updateValue() {
        log.trace("updateValue");
        T item = combo.getValue();
        log.trace("selected={}", item);
        updateDisplayValue(); // update display so cells get refreshed
        if (item != null) {
            settingText = true;
//            updateItems();
            String cellText = getListCellText(listView, item);
            log.trace("cellText={}", cellText);
            textInputControl.setText(cellText);
            textInputControl.home();// move caret to home after selection
//            ((FakeFocusTextField)textField).setFakeFocus(true);
            settingText = false;
        } else {
            settingText = true;
            textInputControl.setText("");
            settingText = false;
        }
        log.trace("value= {}", combo.getValue());
    }

    private Callback<ListView<T>, ListCell<T>> getDefaultCellFactory() {
        return new Callback<ListView<T>, ListCell<T>>() {
            @Override
            public ListCell<T> call(ListView<T> p) {
                
                return new ListCell<T>() {
                    
                    @Override
                    protected void updateItem(T item, boolean empty) {
                        super.updateItem(item, empty);
                        if (item != null && !empty) {
                            setText(item.toString());
                        } else {
                            setText(null);
                        }
                    }
                };
            }
        };
    }

    private TextInputControl createTextInputControl() {
        textInputControl = combo.getEditor();
        textInputControl.promptTextProperty().bind(combo.promptTextProperty());
        textInputControl.focusTraversableProperty().bindBidirectional(combo.focusTraversableProperty());

        textInputControl.focusedProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable o) {
//                log.trace("tf focused= {}", textField.isFocused());
                if (!textInputControl.isFocused()) {
                    if (StringUtils.isEmpty(textInputControl.getText())) {
                        // if text is empty clear value
                        combo.getSelectionModel().clearSelection();
                    }
                    updateValue(); // update/reset value
                    // hide combo when focus traversed to next node
                    combo.hide();
                }
            }
        });

        textInputControl.textProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable o) {
                log.trace("textField-text={}", textInputControl.getText());
                updateFilteredItems(true);
            }
        });

        return textInputControl;
    }

    private void updateFilteredItems(boolean filter) {
        if (settingText) {
            log.trace("setttingText={}", settingText);
            return;
        }
        String text = textInputControl.getText();
        
        if (filter && !StringUtils.isEmpty(text)) {
            // call filter
            ObservableList<T> filtered = FXCollections.observableArrayList();

            for (T item : combo.getItems()) {
                if (combo.getDataFilter().matches(item, text)) {
                    filtered.add(item);
                }
            }

            listView.setItems(filtered);
            listView.getSelectionModel().clearSelection();
            combo.clearSelection();

            // show after filtering is done
            if (!combo.isShowing()) {
                combo.show(); // show popup when typing
            }
        } else {
            // if text empty clear selection and null out
            listView.getSelectionModel().clearSelection();
            updateItems();

            // If have text, try to match selection.
            if (StringUtils.isNotEmpty(text)) {
                for (T item : combo.getItems()) {
                    if (combo.getDataFilter().matches(item, text)) {
                        listView.getSelectionModel().select(item);
                        break;
                    }
                }
            }
        }
    }

    /**
     * Configures popup
     */
    private void configurePopup() {
        if (!getPopup().isShowing()) {
            return; // return if popup hidden
        }

        Point2D point = getPrefPopupPosition();
        configurePopup(point.getX(), point.getY(), getPopupContent().prefWidth(1), getPopupContent().prefHeight(1));
    }

    /**
     * Sets popup x,y and min width/height.
     *
     * @param x
     * @param y
     * @param minWidth
     * @param minHeight
     */
    private void configurePopup(double x, double y, double minWidth, double minHeight) {
        if (!getPopup().isShowing()) {
            return;
        }

        if (x > -1) {
            getPopup().setX(x);
        }

        if (y > -1) {
            getPopup().setY(y);
        }

        if (minWidth > -1) {
            getPopup().setMinWidth(minWidth);
        }

        if (minHeight > -1) {
            getPopup().setMinHeight(minHeight);
        }
    }

    /**
     * Returns popup prefered position.
     *
     * @return Point2D object of pref popup position.
     */
    private Point2D getPrefPopupPosition() {
        return Utils.pointRelativeTo(getSkinnable(), getPopupContent(), HPos.CENTER, VPos.BOTTOM, -7, -10, true);
    }

    //== protected methods ============================================================================================
    @Override
    protected void handleControlPropertyChanged(String property) {
        log.trace("handlePropertyChanged={}", property);

        if (SHOWING_PROP_NAME.equals(property)) {
            if (combo.isShowing()) {
                this.listView.setManaged(true);
                updateFilteredItems(false);
            } else {
                this.listView.setManaged(false);
            }
        }

        super.handleControlPropertyChanged(property);

        switch (property) {
            case ITEMS_PROP_NAME:
                updateItems();
                break;

            case VISIBLE_ROW_COUNT_PROP_NAME:
                updateVisibleRowCount();
                break;

            case CELL_FACTORY_PROP_NAME:
                updateCellFactory();
                break;

            case VALUE_PROP_NAME:
                updateValue();
                break;
            case EDITOR_PROP_NAME: 
                textInputControl = createTextInputControl();
                break;
        }
    }

    @Override
    protected Node getPopupContent() {
        // LATER TODO: return placeholder if listview items is empty.
        return listView;
    }

    @Override
    public Node getDisplayNode() {
        // it is always editable so textField ignoring editable from comboBox base
//        updateTextField();
        return textInputControl;
    }

    // == LAYOUT CALCULATIONS ==============================================================
    @Override
    protected double computeMinWidth(double height, double topInset, double rightInset, double bottomInset,
            double leftInset) {
        return 60.0d;
    }

    @Override
    protected double computePrefWidth(double height, double topInset, double rightInset, double bottomInset,
            double leftInset) {
        double superPW = super.computePrefWidth(height, topInset, rightInset, bottomInset, leftInset);
        double lvPW = listView.prefWidth(height);
        double pw = Math.max(superPW, lvPW);
        configurePopup();
        return pw;
    }

    // == PUBLIC METHODS ================================================================
    public final void updateItems() {
        log.trace("updateItems");
        listViewItems = combo.getItems();
        // force refresh of listView
        listView.setItems(null);
        listView.setItems(listViewItems);
//        filteredItems.setAll(combo.getItems());
//        listView.requestLayout();        
        getSkinnable().requestLayout();       
//        updateDisplayValue();
        refreshListView(listView);
    }

    public ListView<T> getListView() {
        return listView;
    }

    // == UTILITY METHODS ================================================================
    /**
     * Gets maxCellWidth in ListView by counting all rows.
     *
     * @param <T>      Type of listView
     * @param listView listView
     * @return maximum cell width inside listView.
     */
    private static <T> double getMaxCellWidth(ListView listView) {
        return getMaxCellWidth(listView, -1);
    }

    /**
     * Gets maxCellWidth in ListView based on rowsToCount.
     *
     * @param <T>         Type of listView
     * @param listView    listView
     * @param rowsToCount how many rows to count.
     * @return maximum cell width inside listView.
     */
    private static <T> double getMaxCellWidth(ListView listView, int rowsToCount) {
        log.trace("getMaxCellWidth");
        Validate.notNull(listView);

        if (rowsToCount < 1) {
            rowsToCount = -1; // all rows
        }

        double cellWidth;

        if (listView.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)listView.getSkin();
                Method getMaxCellWidthMethod = skin.getClass().getSuperclass().getDeclaredMethod(
                        "getMaxCellWidth", int.class);
                getMaxCellWidthMethod.setAccessible(true);
                cellWidth = (double)getMaxCellWidthMethod.invoke(skin, rowsToCount);
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                log.warn("Encountered error", e);
                cellWidth = Math.max(50, listView.getPrefWidth());
            }
        } else {
            cellWidth = Math.max(50, listView.getPrefWidth());
        }
        log.trace("returning cellWidth= " + cellWidth);
        return cellWidth;
    }

    /**
     * Gets cell text from ListView for specified item.
     *
     * @param <T>      type of ListView.
     * @param listView ListView (required).
     * @param item     item (required).
     * @return text of item if found, empty string otherwise.
     */
    private static <T> String getListCellText(ListView<T> listView, T item) {
        Validate.notNull(listView);
        Validate.notNull(item);
        int index = listView.getItems().indexOf(item);
        String text = "";
        
        if (index != -1) {
            text = getListCellText(listView, index);
        }
        log.trace("getListCellText item= {}, index= {}, text= {}", item, index, text);
        return text;
    }

    /**
     * Gets cell text from listView at specified index.
     *
     * @param <T>      type of ListView
     * @param listView listView
     * @param index    index
     * @return cells text of empty string if not found.
     */
    private static <T> String getListCellText(ListView<T> listView, int index) {
        ListCell<T> cell = getListCell(listView, index);
        // cell text should not be null even if item is null text should be empty string
        return cell == null ? "" : cell.getText();
    }

    /**
     * Gets cell from listView based from specified index.
     *
     * @param <T>      type of list
     * @param listView listView from which we need cell
     * @param index    index of cell
     * @return cell if found null otherwise.
     */
    @SuppressWarnings("unchecked")
    private static <T> ListCell<T> getListCell(ListView<T> listView, int index) {
        Validate.notNull(listView);
//        log.trace("getListCell");
        if (index < 0) {
            return null;
        }
        ListCell<T> cell = null;
        if (listView.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)listView.getSkin();
                //
                Field flowField = skin.getClass().getSuperclass().getDeclaredField("flow");
                flowField.setAccessible(true);
                VirtualFlow flow = (VirtualFlow)flowField.get(skin);
                //
                Method getCellMethod = flow.getClass().getDeclaredMethod("getCell", int.class);
                getCellMethod.setAccessible(true);
                //
                cell = (ListCell<T>)getCellMethod.invoke(flow, index);
            } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
                log.warn("Encountered error", e);
            }
        }
        log.trace("getListCell cell={} textInCell= {}", cell, cell.getText());
        return cell;
    }

    /**
     * Refreshes listView, forces recreating of cells.
     *
     * @param <T>      type of listView
     * @param listView listView that needs refreshing.
     */
    private static <T> void refreshListView(ListView<T> listView) {        
        Validate.notNull(listView);
        log.trace("refreshing listView={}", listView);
        log.trace("refreshing listView itemCount={}", listView.getItems().size());
        if (listView.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)listView.getSkin();
                //
                Field flowField = skin.getClass().getSuperclass().getDeclaredField("flow");
                flowField.setAccessible(true);
                VirtualFlow flow = (VirtualFlow)flowField.get(skin);
                //
                flow.recreateCells();
                //
            } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
                log.warn("Encountered error", e);
            }
        }
    }

    /**
     * Calculates listView pref height depending on maxRows.
     *
     * @param listView ListView
     * @param maxRows  max rows to show
     * @return computed height.
     * @throws NullPointerException if listView is null
     */
    private static double computeListViewPrefHeight(ListView listView, int maxRows) {
        Validate.notNull(listView);
        if (maxRows < 0) {
            maxRows = 5;
        }
        double ph;
        if (listView.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)listView.getSkin();
                Method getVirtualFlowPreferredHeightMethod = skin.getClass().getSuperclass().getDeclaredMethod(
                        "getVirtualFlowPreferredHeight", int.class); // Integer.class throws MethodNotFound
                getVirtualFlowPreferredHeightMethod.setAccessible(true);
                // gets pref height from virtual container based on cell height
                ph = (double)getVirtualFlowPreferredHeightMethod.invoke(skin, maxRows);
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                log.warn("Encountered error", e);
                double itemsPref = listView.getItems().size() * 25; // 25 is pref cell height
                ph = Math.min(itemsPref, 200); // not more then 200
            }
        } else {
            double itemsPref = listView.getItems().size() * 25; // 25 is pref cell height
            ph = Math.min(itemsPref, 200); // not more then 200
        }
        log.debug("lv-ph= {}", ph);
        return ph;
    }

    // == HELPERS =======================================================================
    /**
     * TextField wrapper so we can set focus from outside.
     * maybe to move to another class we may need it somewhere else.
     */
    public static final class FakeFocusTextField extends TextField {

        public void setFakeFocus(boolean value) {
            setFocused(value);
        }
    }

    /**
     * List View implementation with some layout calculation overrides.
     *
     * @param <T> type of listView
     */
    class ComboListViewHelper<T> extends ListView<T> {

        public ComboListViewHelper() {
            super();
//            setFocusTraversable(false); // remove focus traversal
        }

        // == LAYOUT CALCULATIONS =======================================================
        @Override
        protected double computeMinHeight(double d) {
            log.debug("compute mh d= {}", d);
            return 60;
        }

        @Override
        protected double computePrefHeight(double d) {
            // compute pref height according to visible row count.
            double ph = computeListViewPrefHeight(this, combo.getVisibleRowCount());
            log.debug("clv helper ph= {}", ph);
            return ph;
        }

        @Override
        protected double computePrefWidth(double d) {
//            double pw;
//            pw = Math.max(combo.getPrefListViewWidth(), getMaxCellWidth(listView) + 40);
            double pw = Math.max(combo.getWidth(), combo.getPrefListViewWidth());
//            return pw;
            return pw;
        }
    }
}
