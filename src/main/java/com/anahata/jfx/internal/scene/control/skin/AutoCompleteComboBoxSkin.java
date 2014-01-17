/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.AutoCompleteComboBoxBehavior;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.scene.control.skin.ComboBoxPopupControl;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T>
 * TODO: listView is too big
 * TODO: filtering of listView, String since it is coming from TextField
 * TODO: after typing first result should go to text field, typed letters selected, maybe ENTER key to select
 * TODO: be careful with key listeners see which ones are needed
 */
@Slf4j
public class AutoCompleteComboBoxSkin<T> extends ComboBoxPopupControl<T> {

    private final AutoCompleteComboBox<T> combo;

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
        listView = getListView();
        textField = getTextField();
        // update items
        updateItems();
    }

    private void initListeners() {
        registerChangeListener(combo.itemsProperty(), "ITEMS");
    }

    @Override
    protected void handleControlPropertyChanged(String property) {
        super.handleControlPropertyChanged(property);
        if ("ITEMS".equals(property)) {
            updateItems();
        }
    }

    @Override
    protected Node getPopupContent() {
        return listView;
    }

    private ListView<T> getListView() {
        listView = new ListView<>();
        return listView;
    }

    private TextField getTextField() {
        textField = new TextField();
        return textField;
    }

    // == PUBLIC METHODS ================================================================
    public final void updateItems() {
        log.debug("updateItems");
        listViewItems = combo.getItems();
        listView.setItems(listViewItems);
        requestLayout();
    }

    @Override
    public Node getDisplayNode() {
        // it is always editable so textField ignoring editable from comboBox base
        return textField;
    }

}
