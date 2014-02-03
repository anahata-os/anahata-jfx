/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.AutoCompleteComboBoxBehavior;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.Utils;
import com.sun.javafx.scene.control.skin.ComboBoxPopupControl;
import com.sun.javafx.scene.control.skin.VirtualContainerBase;
import com.sun.javafx.scene.control.skin.VirtualFlow;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T> type of combo.
 *            DONE! TODO: listView is too big, now only height is big
 *            TODO: filtering of listView, String since it is coming from TextField
 *            TODO: after typing first result should go to text field, typed letters selected, maybe ENTER key to select
 *            TODO: be careful with key listeners see which ones are needed, enter, space, esc should hide popup
 *            TODO: filter in background
 *            TODO:
 */
@Slf4j
public class AutoCompleteComboBoxSkin<T> extends ComboBoxPopupControl<T> {

    // == STATICS 
    private static final String ITEMS_PROP_NAME = "ITEMS";

    private static final String VISIBLE_ROW_COUNT_PROP_NAME = "VISIBLE_ROW_COUNT";

    private static final String CELL_FACTORY_PROP_NAME = "CELL_FACTORY";

    private static final String VALUE_PROP_NAME = "VALUE";

    private static final String PROMPT_TEXT_PROP_NAME = "PROMPT_TEXT";

    // == FIELDS 
    private final AutoCompleteComboBox<T> combo;

    private ObservableList<T> comboBoxItems;

//    private ObservableList<T> filteredItems = FXCollections.observableArrayList();
    // textfield
    private TextField textField;

    private Callback<ListView<T>, ListCell<T>> cellFactory;

    // listview for popup
    private ListView<T> listView;

    // items that go to listView
    private ObservableList<T> listViewItems;

    // == FLAGS
    private boolean settingText = false;

    private boolean selectBlock = true;

    // pane with list and placeholder
    //private StackPane popupContentPane; 
    // == LISTENERS 
    // == CONTRUCTORS
    public AutoCompleteComboBoxSkin(AutoCompleteComboBox<T> combo) {
        super(combo, new AutoCompleteComboBoxBehavior<>(combo));
        this.combo = combo;
        init();
        initListeners();
    }

    // == PRIVATE METHODS ==============================================================
    private void init() {
        listView = createListView();
        textField = createTextField();

        // update items
        updateItems();
        // update cell factory
        updateCellFactory();
        // update textField
        // update value
        updateValue();
    }

    private void initListeners() {
        registerChangeListener(combo.itemsProperty(), ITEMS_PROP_NAME);
        registerChangeListener(combo.visibleRowCountProperty(), VISIBLE_ROW_COUNT_PROP_NAME);
        registerChangeListener(combo.cellFactoryProperty(), CELL_FACTORY_PROP_NAME);
        registerChangeListener(combo.valueProperty(), VALUE_PROP_NAME);
        //
        combo.focusedProperty().addListener(new ChangeListener<Boolean>() {

            @Override
            public void changed(
                    ObservableValue<? extends Boolean> ov, Boolean oldFocus, Boolean newFocus) {
                log.debug("focus= " + newFocus);

                if (newFocus) {
                    Platform.runLater(new Runnable() {

                        @Override
                        public void run() {
                            AutoCompleteComboBoxSkin.this.textField.requestFocus();
                        }
                    });
                }
//                ((FakeFocusTextField)textField).setFakeFocus(newFocus);
            }
        });
        // 

    }

    private ListView<T> createListView() {
        listView = new ComboListViewHelper<>();
        //
        listView.getSelectionModel().selectedIndexProperty().addListener(new InvalidationListener() {

            @Override
            public void invalidated(Observable o) {
                T item = listView.getSelectionModel().getSelectedItem();
                log.debug("selected item= {}", item);
                // dont set as value in combo until enter or space pressed              
                combo.getSelectionModel().select(item);
            }
        });
        //
        listView.addEventFilter(MouseEvent.MOUSE_RELEASED, new EventHandler<MouseEvent>() {

            @Override
            public void handle(MouseEvent t) {
                //
                EventTarget target = t.getTarget();
                log.debug("mouse released target= {}", target);
                if (target instanceof Parent) {
                    List<String> styleClass = ((Parent)target).getStyleClass();
                    log.debug("styleclasses= {}", styleClass);
                    if (styleClass.contains("thumb")
                            || styleClass.contains("track")
                            || styleClass.contains("decrement-arrow")
                            || styleClass.contains("increment-arrow")) {
                        // return if clicked on any scroll-bar child, dont hide
                        return;
                    }
                }
                //
                combo.hide(); // hide when clicked on list
            }
        });
        //
        listView.setOnKeyPressed(new EventHandler<KeyEvent>() {

            @Override
            public void handle(KeyEvent t) {
                // TODO: move to behavior
                KeyCode keycode = t.getCode();
                // on enter, space, esc hide popup
                if (keycode == KeyCode.ENTER
                        || keycode == KeyCode.SPACE
                        || keycode == KeyCode.TAB) {
                    T item = listView.getSelectionModel().getSelectedItem();
                    // dont set as value in combo until enter or space pressed
                    combo.getSelectionModel().select(item);
                    combo.hide();
                } else if (keycode == KeyCode.ESCAPE) {
                    combo.hide();
                }
            }
        });
        //
        listView.setFocusTraversable(false);
        //
        return listView;
    }

    //
    private void updateVisibleRowCount() {
        if (listView != null) {
            listView.setPrefHeight(computeListViewPrefHeight(listView, combo.getVisibleRowCount()));
        }
    }

    private void updateCellFactory() {
        log.debug("updateCellFactory");
        Callback<ListView<T>, ListCell<T>> cf = combo.getCellFactory();
        // use default if cf is null
        cellFactory = cf != null ? cf : getDefaultCellFactory();
        log.debug("cf= " + cellFactory);
        listView.setCellFactory(cellFactory);
    }

    private void updateValue() {
        log.debug("updateValue");
        T item = combo.getValue();
        if (item != null) {
            settingText = true;
            String listText = getListCellText(listView, item);
            textField.setText(listText);
            settingText = false;
        }
        log.debug("item= {}", item);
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
                        }
                    }
                };
            }
        };
    }

    private TextField createTextField() {
        textField = new FakeFocusTextField();
        // setup textfield
//        textField.setOnKeyPressed(new EventHandler<KeyEvent>() {
//
//            @Override
//            public void handle(KeyEvent t) {                
//                if (t.isShiftDown()) { // when shift pressed hide cuz user is selecting text
//                    combo.hide();
//                }
//            }
//        });
        textField.focusedProperty().addListener(new InvalidationListener() {

            @Override
            public void invalidated(Observable o) {
                log.debug("tf focused= {}", textField.isFocused());
                if (!textField.isFocused()) {
                    T item = combo.getSelectionModel().getSelectedItem();
                    log.debug("item= {}", item);
                    if (item == null) {
                        textField.setText("");
                    }
                }
            }
        });
        textField.promptTextProperty().bind(combo.promptTextProperty());
        textField.focusTraversableProperty().bindBidirectional(combo.focusTraversableProperty());
//        textField.promptTextProperty().bind(combo.promptTextProperty());
        //
        textField.textProperty().addListener(new InvalidationListener() {

            @Override
            public void invalidated(Observable o) {
                if (settingText) { // return on setting text
                    return;
                }
                String text = textField.getText();
                if (!StringUtils.isEmpty(text)) {
                    combo.show(); // show popup when typing
                    log.debug("filtering text= {}", text);
                    // call filter
                    ObservableList<T> filtered = FXCollections.observableArrayList();
                    for (T item : combo.getItems()) {
                        if (combo.getDataFilter().matches(item, text)) {
                            filtered.add(item);
                        }
                    }
                    log.debug("filtering done {}", filtered);
                    listView.setItems(filtered);
                    if (!filtered.isEmpty()) {
//                        listView.getSelectionModel().selectFirst();
                        //
                        T firstItem = filtered.get(0);
                        int caretPosition = textField.getCaretPosition();
                        int anchorPosition = textField.getAnchor();
//                        log.debug("caretPos= " + caretPosition);
//                        log.debug("anchorPos= " + anchorPosition);
//                        log.debug("firstItem= " + firstItem);
                    }
                } else {
                    updateItems();
                }
            }
        });

        return textField;
    }

    // == UTILITY METHODS  ==============================================================
    /**
     * Configures popup
     */
    private void configurePopup() {
        if (!getPopup().isShowing()) {
            return; // return if popup hidden
        }

        Point2D point = getPrefPopupPosition();
        configurePopup(point.getX(),
                       point.getY(),
                       getPopupContent().prefWidth(1),
                       getPopupContent().prefHeight(1));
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
     * @return
     */
    private Point2D getPrefPopupPosition() {
        // com.sun.javafx.Utils has utility methods mostly for used by skins but it also has math, string, color utils
        return Utils.pointRelativeTo(getSkinnable(), getPopupContent(), HPos.CENTER, VPos.BOTTOM, -7, -10, true);
    }

    // == OVERRIDES ==============================================================
    @Override
    protected void handleControlPropertyChanged(String property) {
        super.handleControlPropertyChanged(property);
        //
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
        }
    }

    @Override
    protected Node getPopupContent() {
        // TODO: return placeholder if listview items is empty.
        return listView;
    }

    @Override
    public Node getDisplayNode() {
        // it is always editable so textField ignoring editable from comboBox base
        return textField;
    }

    // == LAYOUT CALCULATIONS ==============================================================
    @Override
    protected double computeMinWidth(double d) {
        return 120.0d;
    }

    @Override
    protected double computePrefWidth(double d) {
        double pw = listView.prefWidth(d);
        configurePopup();
        return pw;
    }

    // == PUBLIC METHODS ================================================================
    public final void updateItems() {
        log.debug("updateItems");
        listViewItems = combo.getItems();
        listView.setItems(listViewItems);
//        filteredItems.setAll(combo.getItems());
        requestLayout();
    }

    public ListView<T> getListView() {
        return listView;
    }

    // == UTILITY METHODS ================================================================
    /**
     * Gets cell text from ListView based on item.
     *
     * @param <T>  type of ListView
     * @param lv   ListView
     * @param item item
     * @return text of item if found, empty string otherwise.
     */
    private static <T> String getListCellText(ListView<T> lv, T item) {
        int index = lv.getItems().indexOf(item);
        String text = "";
        if (index != -1) {
            text = getListCellText(lv, index);
        }
        return text;
    }

    /**
     * Gets cell text from listView at specified index from
     *
     * @param <T>   type of ListView
     * @param lv    listView
     * @param index index
     * @return cells text of empty string if not found.
     */
    private static <T> String getListCellText(ListView<T> lv, int index) {
        ListCell<T> cell = getListCell(lv, index);
        // cell text should not be null even if item is null text should be empty string
        return cell == null ? "" : cell.getText();
    }

    /**
     * Gets cell from index
     *
     * @param <T>   type of list
     * @param lv    listView from which we need cell
     * @param index index of cell
     * @return cell if found null otherwise.
     */
    private static <T> ListCell<T> getListCell(ListView<T> lv, int index) {
        Validate.notNull(lv);
        log.debug("getListCell");
        if (index < 0) {
            return null;
        }
        ListCell<T> cell = null;
        if (lv.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)lv.getSkin();
                //
                Field flowField = skin.getClass().getSuperclass().getDeclaredField("flow");
                flowField.setAccessible(true);
                VirtualFlow flow = (VirtualFlow)flowField.get(skin);
                //
                Method getCellMethod = flow.getClass().getDeclaredMethod("getCell", int.class);
                getCellMethod.setAccessible(true);
                //
                cell = (ListCell<T>)getCellMethod.invoke(flow, index);
            } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException | NoSuchMethodException | InvocationTargetException ignored) {
                // maybe log.trace??
                ignored.printStackTrace();
            }
        }
        return cell;
    }

    /**
     * Calculates listView prefHeight based on visibleRowCount property
     *
     * @return listView prefHeight.
     */
    private static double computeListViewPrefHeight(ListView lv, int maxRows) {
        Validate.notNull(lv);
        if (maxRows < 0) {
            maxRows = 5;
        }
        double ph;
        if (lv.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)lv.getSkin();
                Method getVirtualFlowPreferredHeightMethod = skin.getClass().getSuperclass().getDeclaredMethod(
                        "getVirtualFlowPreferredHeight", int.class); // Integer.class throws MethodNotFound
                getVirtualFlowPreferredHeightMethod.setAccessible(true);
                // gets pref height from virtual container based on cell height
                ph = (double)getVirtualFlowPreferredHeightMethod.invoke(skin, maxRows);
                // end reflection
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException ignored) {
                // ignored
                ignored.printStackTrace();
                double itemsPref = lv.getItems().size() * 25; // 25 is pref cell height
                ph = Math.min(itemsPref, 200); // not more then 200
            }
        } else {
            double itemsPref = lv.getItems().size() * 25; // 25 is pref cell height
            ph = Math.min(itemsPref, 200); // not more then 200
        }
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
            return 60;
        }

        @Override
        protected double computePrefHeight(double d) {
            // compute pref height according to visible row count.
            return computeListViewPrefHeight(this, combo.getVisibleRowCount());
        }

        @Override
        protected double computePrefWidth(double d) {
            double pw = Math.max(100.0d, combo.getWidth());
            return pw;
        }

    }

}
