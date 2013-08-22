package com.anahata.jfx.bind;

import javafx.beans.property.BooleanProperty;

/**
 * A bind form has form modified and form valid properties that can be bound to, and validation functionality.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public interface BindForm {
    /**
     * A property indicating if the form is valid.
     * 
     * @return The form valid property.
     */
    BooleanProperty formValidProperty();
    
    /**
     * A property indicating if the form has been modified.
     * 
     * @return The form modified property.
     */
    BooleanProperty formModifiedProperty();
    
    /**
     * Validate the full state of the bean.
     * 
     * @param publishError Set to true to display validation errors on fields, false not to.
     */
    void validate(boolean publishError);
    
    /**
     * Bind all fields from the model to the UI.
     */
    void bindFromModel();
}
