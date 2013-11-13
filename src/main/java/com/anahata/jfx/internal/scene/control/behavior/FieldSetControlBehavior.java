package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.scene.control.FieldSetControl;
import com.sun.javafx.scene.control.behavior.BehaviorBase;

/**
 *
 * @param <C> FieldSetControl type.
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetControlBehavior<C extends FieldSetControl> extends BehaviorBase<FieldSetControl> {
    public FieldSetControlBehavior(FieldSetControl fieldSetControl) {
        super(fieldSetControl);
    }
}
