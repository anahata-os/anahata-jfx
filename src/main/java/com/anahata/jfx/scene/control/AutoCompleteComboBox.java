package com.anahata.jfx.scene.control;

import com.sun.javafx.scene.control.skin.ComboBoxListViewSkin;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.ComboBox;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import lombok.Getter;

/**
 * Auto-complete combo box.
 *
 * @param <T> The item type.
 * @author Sai Dandem
 * @author Robert Nagajek
 */
public class AutoCompleteComboBox<T> extends ComboBox<T> {
    //== constants ====================================================================================================
    
    private static final double PREF_HEIGHT = 21.0d;

    //== attributes ===================================================================================================
    
    @Getter
    private final List<T> unfilteredList = new ArrayList<>();

    private BooleanProperty onlyAllowPredefinedItems = new SimpleBooleanProperty(true);

    //== init =========================================================================================================
    
    /**
     * Creates a new {@link AutoFillComboBox}.
     */
    public AutoCompleteComboBox() {
        super();
        setPrefHeight(PREF_HEIGHT);
        this.setEditable(true);
        
        this.addEventFilter(KeyEvent.ANY, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (event.getCode() == KeyCode.LEFT) {
                    hide();
                    event.consume();
                }
                
                if (event.getCode() == KeyCode.RIGHT) {
                    hide();
                    event.consume();

                }
                
                if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.DOWN) {
                    event.consume();
                }
            }
        });

        final KeyCombination keyCombination = KeyCombination.keyCombination("Ctrl+A");
        
        this.getEditor().setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                // Forcefully selecting all text in the textfield on click on Ctrl+A when the list view is open
                if (keyCombination.match(event)) {
                    getEditor().selectAll();
                    return;
                }
                
                final KeyCode eventCode = event.getCode();
                
                if (!eventCode.equals(KeyCode.LEFT) && !eventCode.equals(KeyCode.RIGHT)
                        && !eventCode.equals(KeyCode.ENTER)) {
                    show();
                }
                
                if (!(eventCode.equals(KeyCode.TAB) || eventCode.equals(KeyCode.CONTROL)
                        || eventCode.equals(KeyCode.UP) || eventCode.equals(KeyCode.DOWN))) {
                    // don't filter on tab,control, up and down
                    filterBasedOnString(getEditor().getText());
                }
            }
        });

        // scrolling the scrollbar to the selected item
        this.setOnShown(new EventHandler<Event>() {
            @Override
            public void handle(Event event) {
                // Work around; need to check for proper solution.
                final int selectedIndex = getSelectionModel().getSelectedIndex();
                final ComboBoxListViewSkin<?> skin = (ComboBoxListViewSkin<?>)getSkin();
                skin.getListView().scrollTo(selectedIndex < 0 ? 0 : selectedIndex);

            }
        });
    }

    //== public methods ===============================================================================================
    
    public BooleanProperty onlyAllowPredefinedItemsProperty() {
        return onlyAllowPredefinedItems;
    }
    
    /**
     * Set to add only the values from the list and not the free text values.
     *
     * @param onlyAllowPredefinedItems
     */
    public void setOnlyAllowPredefinedItems(boolean onlyAllowPredefinedItems) {
        this.onlyAllowPredefinedItems.set(onlyAllowPredefinedItems);
    }

    /**
     * Checks whether free text values are allowed or not.
     *
     * @return true if only set values allowed, false if free text allowed.
     */
    public boolean isOnlyAllowPredefinedItems() {
        return onlyAllowPredefinedItems.get();
    }

    /**
     * Clears the selection of the combobox.
     */
    public void clearSelection() {
        super.getSelectionModel().clearSelection();
        super.getEditor().setText("");
        super.getEditor().clear();
    }

    /**
     * Clears all the items in the combobox.
     */
    public void clearItems() {
        unfilteredList.clear();
        super.getItems().clear();
    }

    /**
     * setting items to combobox the method is renamed from setItems() to
     * setRecords() as setItems() method is a final method in ComboBox class, so
     * can not override it.
     *
     * @param list
     */
    public void setRecords(List<T> list) {
        unfilteredList.clear();
        unfilteredList.addAll(list);
        super.getItems().setAll(list);
    }

    //== protected methods ============================================================================================
    
    /**
     * Filters the list from "unfilteredList" based on the entered string and set the resultant list to the combobox.
     *
     * @param newval
     */
    protected void filterBasedOnString(String newval) {
        if (newval == null || newval.equals("")) {
            super.getItems().setAll(unfilteredList);
        } else {
            int caretPosition = super.getEditor().getCaretPosition();
            super.getItems().clear();
            
            for (T item : unfilteredList) {
                String str;
                
                if (getConverter() == null) {
                    str = item.toString().toLowerCase();
                } else {
                    str = getConverter().toString(item).toLowerCase();
                }

                boolean containsParts = true;
                final String[] splitted = newval.toLowerCase().split("\\s+");
                
                for (final String splitPart : splitted) {
                    if (!splitPart.isEmpty() && !str.contains(splitPart)) {
                        containsParts = false;
                    }
                }
                
                if (containsParts) {
                    super.getItems().add(item);
                }

            }
            
            // if a value was selected and then removed the string is cleared which shouldn't happen
            super.getEditor().setText(newval);
            super.getEditor().positionCaret(caretPosition);
        }
    }
}
