package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.scene.control.FieldSet;
import com.sun.javafx.scene.control.behavior.BehaviorBase;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @param <C> FieldSet
 */
public class FieldSetBehavior<C extends FieldSet> extends BehaviorBase<FieldSet> {
    public FieldSetBehavior(FieldSet fieldSetControl) {
        super(fieldSetControl);
    }
}
