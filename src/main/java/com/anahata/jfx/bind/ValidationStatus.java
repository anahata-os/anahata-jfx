package com.anahata.jfx.bind;

import com.anahata.jfx.binding.BooleanArrayBinding;
import com.anahata.jfx.binding.BooleanArrayBinding.BindingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import lombok.Getter;
import org.apache.commons.lang3.Validate;

/**
 * Validation status of properties for validation groups.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class ValidationStatus {
    @Getter
    private Class<?> validationGroup;

    private SetProperty<String> invalidProperties = new SimpleSetProperty<>(
            FXCollections.observableSet(new HashSet<String>()));

    private BooleanProperty valid = new SimpleBooleanProperty(true);

    public ValidationStatus(Class<?> validationGroup, Collection<? extends BindForm> bindForms) {
        Validate.notNull(validationGroup);
        Validate.notNull(bindForms);
        this.validationGroup = validationGroup;
        List<ReadOnlyBooleanProperty> binds = new ArrayList<>();

        for (BindForm bindForm : bindForms) {
            bindForm.addValidationGroup(validationGroup);
            binds.add(bindForm.getFormValidProperty(validationGroup));
        }

        BooleanArrayBinding binding = new BooleanArrayBinding(BindingMode.AND, binds);
        valid.bind(invalidProperties.emptyProperty().and(binding));
    }
    
    public void rebind(Collection<? extends BindForm> bindForms) {
        Validate.notNull(bindForms);
        valid.unbind();
        List<ReadOnlyBooleanProperty> binds = new ArrayList<>();

        for (BindForm bindForm : bindForms) {
            bindForm.addValidationGroup(validationGroup);
            binds.add(bindForm.getFormValidProperty(validationGroup));
        }

        BooleanArrayBinding binding = new BooleanArrayBinding(BindingMode.AND, binds);
        valid.bind(invalidProperties.emptyProperty().and(binding));
    }
    
    public ReadOnlyBooleanProperty validProperty() {
        return valid;
    }
    
    public boolean isValid() {
        return valid.get();
    }
    
    public void unbind() {
        valid.unbind();
    }
    
    public void setValid(String propertyName) {
        Validate.notNull(propertyName);
        invalidProperties.remove(propertyName);
    }
    
    public void setInvalid(String propertyName) {
        Validate.notNull(propertyName);
        invalidProperties.add(propertyName);
    }
}
