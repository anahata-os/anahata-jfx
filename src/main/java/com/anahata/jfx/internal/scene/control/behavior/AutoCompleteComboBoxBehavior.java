/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.scene.control.behavior.ComboBoxBaseBehavior;
import com.sun.javafx.scene.control.behavior.KeyBinding;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.SingleSelectionModel;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T>
 */
@Slf4j
public class AutoCompleteComboBoxBehavior<T> extends ComboBoxBaseBehavior<T> {

    // == STATIC
    protected static final List<KeyBinding> AUTO_COMBO_BINDINGS = new ArrayList<>();

    private static final String SELECT_PREVIOUS_ACTION = "selectPrevious";

    private static final String SELECT_NEXT_ACTION = "selectNext";

    static {
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.UP, KeyEvent.KEY_PRESSED, SELECT_PREVIOUS_ACTION));
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.DOWN, KeyEvent.KEY_PRESSED, SELECT_NEXT_ACTION));
        AUTO_COMBO_BINDINGS.addAll(COMBO_BOX_BASE_BINDINGS);
    }

    // == FIELDS
    final AutoCompleteComboBox<T> combo;

    // == CONTRUCTORS
    public AutoCompleteComboBoxBehavior(AutoCompleteComboBox<T> combo) {
        super(combo);
        this.combo = combo;        
        init();
    }

    // == PRIVATE METHODS
    private void init() {
//        log.debug("behavior init");
    }

    // == OVERRIDES
    @Override
    protected List<KeyBinding> createKeyBindings() {
        return AUTO_COMBO_BINDINGS;
    }

    @Override
    protected void callAction(String actionName) {
        log.debug("calling action= {}", actionName);
        if (SELECT_PREVIOUS_ACTION.equals(actionName)) {
            selectPrevious();
        } else if (SELECT_NEXT_ACTION.equals(actionName)) {
            selectNext();
        } else {
            super.callAction(actionName);
        }
    }

    // == ACTIONS 
    private void selectPrevious() {
        SingleSelectionModel selectionModel = combo.getSelectionModel();
        log.debug("selectionModel= {}", selectionModel);
        if (selectionModel == null) {
            return;
        }
        selectionModel.selectPrevious();
    }

    private void selectNext() {
        SingleSelectionModel selectionModel = combo.getSelectionModel();
        log.debug("selectionModel= {}", selectionModel);
        if (selectionModel == null) {
            return;
        }
        selectionModel.selectNext();
    }
}
