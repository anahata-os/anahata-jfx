package com.anahata.jfx.bind;

import java.util.Set;
import javafx.beans.property.ReadOnlyBooleanProperty;

/**
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public interface Validations {
    /**
     * Add a validation group to the validation processing.
     *
     * @param validationGroup The validation group.
     */
    void addValidationGroup(Class<?> validationGroup);

    /**
     * Remove a validation group from processing.
     *
     * @param validationGroup The validation group.
     */
    void removeValidationGroup(Class<?> validationGroup);
    
    /**
     * Remove all validation groups.
     */
    void clearValidationGroups();
    
    /**
     * Get the valid property for a given validation group.
     *
     * @param validationGroup The validation group. Required.
     * @return The form valid property for the validation group.
     * @throws NullPointerException  If validationGroup is null.
     * @throws IllegalStateException If the validation group was not set on this binder.
     *
     */
    ReadOnlyBooleanProperty getFormValidProperty(Class<?> validationGroup);

    void setValid(String propertyName, Class<?> validationGroup);

    void setInvalid(String propertyName, Class<?> validationGroup);

    /**
     * Get validations added here.
     *
     * @return The validations.
     */
    Set<Class<?>> getValidations();
}
