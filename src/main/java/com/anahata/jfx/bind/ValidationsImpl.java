package com.anahata.jfx.bind;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import lombok.NonNull;
import org.apache.commons.lang3.Validate;

/**
 * Contains a set of ValidationStatus objects.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class ValidationsImpl implements Validations {
    private Collection<? extends BindForm> bindForms;
    
    private final Map<Class<?>, ValidationStatus> validations = new HashMap<>();
    
    private Binder rootBinder;
    
    public ValidationsImpl(Binder rootBinder, @NonNull Collection<? extends BindForm> bindForms) {
        this.rootBinder = rootBinder;
        this.bindForms = bindForms;
    }
    
    public void rebind(Collection<? extends BindForm> bindForms) {
        Validate.notNull(bindForms);
        this.bindForms = bindForms;
        
        for (ValidationStatus status : validations.values()) {
            status.rebind(bindForms);
        }
    }
    
    /**
     * Add a validation group to the validation processing.
     * 
     * @param validationGroup The validation group.
     */
    @Override
    public void addValidationGroup(Class<?> validationGroup) {
        if (validations.containsKey(validationGroup)) {
            return;
        }
        
        final ValidationStatus status = new ValidationStatus(rootBinder, validationGroup, bindForms);
        validations.put(validationGroup, status);
    }
    
    /**
     * Remove a validation group from processing.
     * 
     * @param validationGroup The validation group.
     */
    @Override
    public void removeValidationGroup(Class<?> validationGroup) {
        ValidationStatus status = validations.remove(validationGroup);
        status.unbind();
        
        for (BindForm bindForm : bindForms) {
            bindForm.getValidationActive(validationGroup).unbind();
            bindForm.removeValidationGroup(validationGroup);
        }
    }

    @Override
    public BooleanProperty getValidationActive(Class<?> validationGroup) {
        Validate.notNull(validationGroup);
        ValidationStatus status = validations.get(validationGroup);
        Validate.isTrue(status != null, "The validation group %s was not defined", validationGroup.getSimpleName());
        return status.activeProperty();
    }
    
    /**
     * Get the valid property for a given validation group.
     * 
     * @param validationGroup The validation group. Required.
     * @return The form valid property for the validation group.
     * @throws NullPointerException     If validationGroup is null.
     * @throws IllegalArgumentException If the validation group was not set on this binder.
     */
    @Override
    public ReadOnlyBooleanProperty getFormValidProperty(Class<?> validationGroup) {
        Validate.notNull(validationGroup);
        ValidationStatus status = validations.get(validationGroup);
        Validate.isTrue(status != null, "The validation group %s was not defined", validationGroup.getSimpleName());
        return status.validProperty();
    }
    
    @Override
    public void setValid(String propertyName, Class<?> validationGroup) {
        ValidationStatus status = validations.get(validationGroup);
        Validate.validState(status != null,
                "Could not set valid status for property %s in validation group %s as the validation group is missing",
                propertyName, validationGroup.getSimpleName());
        status.setValid(propertyName);
    }
    
    @Override
    public void setInvalid(String propertyName, Class<?> validationGroup) {
        ValidationStatus status = validations.get(validationGroup);
        Validate.validState(status != null,
                "Could not set invalid status for property %s in validation group %s as the validation group is missing",
                propertyName, validationGroup.getSimpleName());
        status.setInvalid(propertyName);
    }
    
    /**
     * Get validations added here.
     * 
     * @return The validations.
     */
    @Override
    public Set<Class<?>> getValidations() {
        return validations.keySet();
    }
    
    public void unbind() {
        for (Class<?> validationGroup : validations.keySet()) {
            removeValidationGroup(validationGroup);
        }
    }
    
    @Override
    public void setValidationRequired() {
        for (BindForm bindForm : bindForms) {
            bindForm.setValidationRequired();
        }
    }
    
    public void setRootBinder(Binder binder) {
        rootBinder = binder;
        
        for (ValidationStatus status : validations.values()) {
            status.setRootBinder(rootBinder);
        }
    }
}
