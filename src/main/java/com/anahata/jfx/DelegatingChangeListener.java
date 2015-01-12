/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import lombok.AllArgsConstructor;
/**
 * Listener for changes to either ObservableValues or ObservableLists
 * @author pablo
 */
@AllArgsConstructor
public class DelegatingChangeListener<T> implements ChangeListener<T>, ListChangeListener<T>{
    
    private Runnable delegate;
    
    @Override
    public void changed(
            ObservableValue<? extends T> observable, T oldValue, T newValue) {
        delegate.run();
    }

    @Override
    public void onChanged(
            Change<? extends T> c) {
        delegate.run();
    }
    
}
