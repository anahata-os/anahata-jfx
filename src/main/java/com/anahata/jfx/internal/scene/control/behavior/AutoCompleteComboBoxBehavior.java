/*
 *  Copyright © - 2013 Anahata Technologies.
 */

package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.sun.javafx.scene.control.behavior.ComboBoxBaseBehavior;
/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <T>
 */
public class AutoCompleteComboBoxBehavior<T> extends ComboBoxBaseBehavior<T> {

    final AutoCompleteComboBox<T> combo;
    
    public AutoCompleteComboBoxBehavior(AutoCompleteComboBox<T> combo) {
        super(combo);
        this.combo = combo;
        init();
    }
    
    private void init() {

    }
    
}
