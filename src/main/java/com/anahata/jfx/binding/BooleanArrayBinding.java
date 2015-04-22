package com.anahata.jfx.binding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.BooleanExpression;
import org.apache.commons.lang3.Validate;

/**
 * A binding to an array of observable boolean values, that only returns true if all observed booleans are true.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class BooleanArrayBinding extends BooleanBinding {
    private BindingMode bindingMode;
    
    private List<? extends BooleanExpression> booleans;
    
    /**
     * Construct with booleans to bind to.
     * 
     * @param bindingMode The binding mode. Required.
     * @param booleans The booleans.
     * @throws NullPointerException If bindingMode is null.
     */
    public <T extends BooleanExpression> BooleanArrayBinding(BindingMode bindingMode, T... booleans) {
        Validate.notNull(bindingMode);
        this.bindingMode = bindingMode;
        
        if (booleans != null) {
            this.booleans = new ArrayList<>(Arrays.asList(booleans));
        }
        
        super.bind(booleans);        
    }

    /**
     * Construct with booleans to bind to.
     * 
     * @param bindingMode The binding mode. Required.
     * @param booleans The booleans.
     * @throws NullPointerException If bindingMode is null.
     */
    public BooleanArrayBinding(BindingMode bindingMode, Collection<? extends BooleanExpression> booleans) {        
        Validate.notNull(bindingMode);
        this.bindingMode = bindingMode;
        
        if (booleans != null) {
            this.booleans = new ArrayList<>(booleans);
            super.bind(booleans.toArray(new BooleanExpression[booleans.size()]));
        } else {
            super.bind(new BooleanExpression[0]);
        }        
    }

    @Override
    protected boolean computeValue() {
        if (bindingMode == BindingMode.AND) {
            return computeAnd();
        }
        
        return computeOr();
    }
    
    private boolean computeAnd() {        
        for (BooleanExpression bool : booleans) {            
            if (!bool.get()) {
                return false;
            }
        }

        return true;
    }
    
    private boolean computeOr() {
        for (BooleanExpression bool : booleans) {
            if (bool.get()) {
                return true;
            }
        }

        return false;
    }
    
    /**
     * How to combine boolean values, using AND or OR.
     */
    public static enum BindingMode {
        AND,
        OR;
    }
    
    public String toString() {
        String s = "BooleanArrayBinding(mode=" + this.bindingMode +", booleans=";
        for (BooleanExpression aBoolean : booleans) {
            s+= aBoolean + ",";
        }
        return s;
    }
}
