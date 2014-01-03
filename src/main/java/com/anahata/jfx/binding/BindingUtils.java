/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.anahata.jfx.binding;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.value.ObservableObjectValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;
/**
 * JavaFX Binding Utilities.
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class BindingUtils {
    
    /**
     * Creates <BooleanBinding> that checks if <ObservableObjectValue> is instance of some class
     * @param oov <ObservableObjectValue> to check instance
     * @param clazz class that we are checking.
     * @return <BooleanBinding> instance
     */
    public static BooleanBinding isInstanceOf(final ObservableObjectValue<?> oov, final Class<?> clazz) {
        Validate.notNull(oov);
        Validate.notNull(clazz);
        return new BooleanBinding() {
            {
                super.bind(oov);
            }

            @Override
            public void dispose() {
                super.unbind(oov);
            }

            @Override
            protected boolean computeValue() {
                log.debug("oov= {}", oov);
                return (oov == null ? false : (clazz.isInstance(oov.get())));
            }

            @Override
            public ObservableList<?> getDependencies() {
                return FXCollections.singletonObservableList(oov);
            }

        };
    }
    
     /**
     * Creates <BooleanBinding> that checks if <ObservableObjectValue> is instance of some class
     * @param oov <ObservableObjectValue> to check instance
     * @param clazzes classes that we are checking.
     * @return <BooleanBinding> instance
     */
    public static BooleanBinding isInstanceOf(final ObservableObjectValue<?> oov, final Class<?>... clazzes) {
        Validate.notNull(oov);
        Validate.noNullElements(clazzes);
        return new BooleanBinding() {
            {
                super.bind(oov);
            }

            @Override
            public void dispose() {
                super.unbind(oov);
            }

            @Override
            protected boolean computeValue() {
                log.debug("oov= {}", oov);
                if(oov == null) {
                    return false;
                }
                Object obj = oov.get();
                for(Class c : clazzes) {
                    if(c.isInstance(obj)) {
                        return true;
                    }
                }
                return false;
            }

            @Override
            public ObservableList<?> getDependencies() {
                return FXCollections.singletonObservableList(oov);
            }

        };
    }
}
