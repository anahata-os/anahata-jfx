/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.AutoCompleteComboBoxBehavior;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.Utils;
import com.sun.javafx.scene.control.skin.ComboBoxPopupControl;
import com.sun.javafx.scene.control.skin.VirtualContainerBase;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T>
 *            DONE! TODO: listView is too big, now only height is big
 *            TODO: filtering of listView, String since it is coming from TextField
 *            TODO: after typing first result should go to text field, typed letters selected, maybe ENTER key to select
 *            TODO: be careful with key listeners see which ones are needed
 *            TODO: filter in background
 */
@Slf4j
public class AutoCompleteComboBoxSkin<T> extends ComboBoxPopupControl<T> {

    private final AutoCompleteComboBox<T> combo;

    private ObservableList<T> comboBoxItems;

    private ObservableList<T> filteredItems;
    // textfield
    private TextField textField;

    // listview for popup
    private ListView<T> listView;

    // items that go to listView
    private ObservableList<T> listViewItems;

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
    }

    private void initListeners() {
        registerChangeListener(combo.itemsProperty(), "ITEMS");
        registerChangeListener(combo.visibleRowCountProperty(), "VISIBLE_ROW_COUNT");
    }

    private ListView<T> createListView() {
        listView = new ComboListViewHelper<>();
        return listView;
    }

    private TextField createTextField() {
        textField = new TextField();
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
     * Returns popup prefered position
     * @return 
     */
    private Point2D getPrefPopupPosition() {
        // com.sun.javafx.Utils has utility methods mostly for used by skins but it also has math, string, color utils
        return Utils.pointRelativeTo(getSkinnable(), getPopupContent(), HPos.CENTER, VPos.BOTTOM, -7, -10, true);
    }
    
    private void updateVisibleRowCount() {
        if (listView != null) {
            listView.setPrefHeight(computeListViewPrefHeight(listView, combo.getVisibleRowCount()));
        }
    }

    // == OVERRIDES ==============================================================
    @Override
    protected void handleControlPropertyChanged(String property) {
        super.handleControlPropertyChanged(property);
        switch (property) {
            case "ITEMS":
                updateItems();
                break;
            case "VISIBLE_ROW_COUNT":
                updateVisibleRowCount();
                break;
        }
    }

    @Override
    protected Node getPopupContent() {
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
        requestLayout();
    }

    public ListView<T> getListView() {
        return listView;
    }
    // == UTILITY METHODS ================================================================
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
        System.out.println("computing listView pref Height");
        double ph;
        if (lv.getSkin() instanceof VirtualContainerBase) {
            try {
                VirtualContainerBase<?, ?, ?> skin = (VirtualContainerBase<?, ?, ?>)lv.getSkin();
                // reflection, bad approach maybe to put this class into com.sun.javafx.control.skin package to avoid reflection??
                // or maybe into some Util class it could be useful in other places also.
                Method getVirtualFlowPreferredHeightMethod = skin.getClass().getSuperclass().getDeclaredMethod(
                        "getVirtualFlowPreferredHeight", int.class); // Integer.class throws MethodNotFound
                getVirtualFlowPreferredHeightMethod.setAccessible(true);
                // gets pref height from virtual container based on cell height
                ph = (double)getVirtualFlowPreferredHeightMethod.invoke(skin, maxRows);
                // end reflection
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException ignored) {
                // ignored
//                ignored.printStackTrace();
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
     * List View implementation with some layout calculation overrides.
     * @param <T>  type of listView
     */   
    class ComboListViewHelper<T> extends ListView<T> {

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
