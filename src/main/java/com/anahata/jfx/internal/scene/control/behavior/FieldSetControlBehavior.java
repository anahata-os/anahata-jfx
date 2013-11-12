/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.anahata.jfx.internal.scene.control.behavior;

import com.anahata.jfx.scene.control.FieldSetControl;
import com.sun.javafx.scene.control.behavior.BehaviorBase;
/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetControlBehavior<C extends FieldSetControl> extends BehaviorBase<FieldSetControl>{

    public FieldSetControlBehavior(FieldSetControl fieldSetControl) {
        super(fieldSetControl);
    }
    
}
