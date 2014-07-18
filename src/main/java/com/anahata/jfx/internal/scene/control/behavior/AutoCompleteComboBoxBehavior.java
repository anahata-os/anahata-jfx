/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.internal.scene.control.skin.AutoCompleteComboBoxSkin;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.scene.control.behavior.ComboBoxBaseBehavior;
import com.sun.javafx.scene.control.behavior.KeyBinding;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.SelectionModel;
import javafx.scene.control.Skin;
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
    //== constants ====================================================================================================

    protected static final List<KeyBinding> AUTO_COMBO_BINDINGS = new ArrayList<>();

    private static final String SELECT_PREVIOUS_ACTION = "selectPrevious";

    private static final String SELECT_NEXT_ACTION = "selectNext";

    private static final String TOGGLE_POPUP_ACTION = "togglePopup";

    private static final String SELECT_ACTION = "select";

    private static final String SELECT_AND_TRAVERSE_ACTION = "selectAndTraverse";

    static {
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.UP, KeyEvent.KEY_PRESSED, SELECT_PREVIOUS_ACTION));
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.DOWN, KeyEvent.KEY_PRESSED, SELECT_NEXT_ACTION));
        // select keys
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.ENTER, KeyEvent.KEY_RELEASED, SELECT_ACTION));
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.SPACE, KeyEvent.KEY_RELEASED, SELECT_ACTION));
        AUTO_COMBO_BINDINGS.add(new KeyBinding(KeyCode.TAB, KeyEvent.KEY_RELEASED, SELECT_AND_TRAVERSE_ACTION));
        AUTO_COMBO_BINDINGS.addAll(COMBO_BOX_BASE_BINDINGS);
    }

    //== attributes ===================================================================================================
    
    final AutoCompleteComboBox<T> combo;

    //== init =========================================================================================================
    
    public AutoCompleteComboBoxBehavior(AutoCompleteComboBox<T> combo) {
        super(combo, AUTO_COMBO_BINDINGS);
        this.combo = combo;
    }

    //== actions ======================================================================================================
    
    public void selectAndTraverse() {
        // select
        Skin skin = combo.getSkin();
        
        if (skin instanceof AutoCompleteComboBoxSkin) {
            AutoCompleteComboBoxSkin comboSkin = (AutoCompleteComboBoxSkin)skin;
            SelectionModel selectionModel = comboSkin.getListView().getSelectionModel();
            log.trace("selectionModel={}", selectionModel);
            
            if (selectionModel == null) {
                return;
            }
            
            @SuppressWarnings("unchecked")
            T item = (T)selectionModel.getSelectedItem();
            
            if (item != null) {
                combo.getSelectionModel().select(item);
            } 
        }
        
        // hide and traverse focus
        if (combo.isShowing()) {
            hide();
            traverseNext();
        }
    }

    public void select() {
        Skin skin = combo.getSkin();
        log.debug("select skin= {}", skin);
        log.debug("skin instance of ACCBS= {}", (skin instanceof AutoCompleteComboBoxSkin));
        log.debug("skin assignable of ACCBS= {}", (skin.getClass().isAssignableFrom(AutoCompleteComboBoxSkin.class)));
        if (skin instanceof AutoCompleteComboBoxSkin) {
            AutoCompleteComboBoxSkin comboSkin = (AutoCompleteComboBoxSkin)skin;
            SelectionModel selectionModel = comboSkin.getListView().getSelectionModel();
            log.trace("selectionModel={}", selectionModel);
            
            if (selectionModel == null) {
                return;
            }
            
            @SuppressWarnings("unchecked")
            T item = (T)selectionModel.getSelectedItem();
            log.trace("selecting item= {}", item);
            combo.getSelectionModel().select(item);
            
            combo.requestFocus();
//            hide();
        }
        hide();
    }

    public void selectPrevious() {
        Skin skin = combo.getSkin();
        
        if (combo.isShowing() && skin instanceof AutoCompleteComboBoxSkin) {
            AutoCompleteComboBoxSkin comboSkin = (AutoCompleteComboBoxSkin)skin;
            SelectionModel selectionModel = comboSkin.getListView().getSelectionModel();
            log.trace("selectionModel={}", selectionModel);
            
            if (selectionModel == null) {
                return;
            }
            
            selectionModel.selectPrevious();
        }
    }

    public void selectNext() {
        Skin skin = combo.getSkin();
        
        if (combo.isShowing() && skin instanceof AutoCompleteComboBoxSkin) {
            AutoCompleteComboBoxSkin comboSkin = (AutoCompleteComboBoxSkin)skin;
            SelectionModel selectionModel = comboSkin.getListView().getSelectionModel();
            log.trace("selectionModel={}", selectionModel);
            
            if (selectionModel == null) {
                return;
            }
            
            selectionModel.selectNext();
        }
    }
    
    //== protected methods ============================================================================================      

    @Override
    protected void callAction(String actionName) {
        log.trace("calling action={}", actionName);
        
        switch (actionName) {
            case SELECT_PREVIOUS_ACTION:
                selectPrevious();
                break;
                
            case SELECT_NEXT_ACTION:
                selectNext();
                break;
                
            case SELECT_ACTION:
                select();
                break;
                
            case SELECT_AND_TRAVERSE_ACTION:
                selectAndTraverse();
                break;
                
            default:
                super.callAction(actionName);
                break;
        }
    }
}
