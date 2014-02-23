package com.anahata.jfx.bind;

import com.anahata.jfx.binding.BooleanArrayBinding;
import com.anahata.jfx.binding.BooleanArrayBinding.BindingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.apache.commons.lang3.Validate;

/**
 * Validation status of properties for validation groups.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class ValidationStatus {
    @Setter
    private Binder rootBinder;
    
    @Getter
    private final Class<?> validationGroup;

    private final SetProperty<String> invalidProperties = new SimpleSetProperty<>(
            FXCollections.observableSet(new HashSet<String>()));

    private final BooleanProperty valid = new SimpleBooleanProperty(true);
    
    private final BooleanProperty active = new SimpleBooleanProperty(true);
    
    private Collection<? extends BindForm> bindForms;
    
    public ValidationStatus(@NonNull Binder rootBinder, @NonNull Class<?> validationGroup,
            @NonNull Collection<? extends BindForm> newBindForms) {
        this.rootBinder = rootBinder;
        this.validationGroup = validationGroup;
        bindForms = newBindForms;
        List<ReadOnlyBooleanProperty> binds = new ArrayList<>();

        for (BindForm bindForm : newBindForms) {
            bindForm.addValidationGroup(validationGroup);
            bindForm.getValidationActive(validationGroup).bind(active);
            binds.add(bindForm.getFormValidProperty(validationGroup));
        }

        BooleanArrayBinding binding = new BooleanArrayBinding(BindingMode.AND, binds);
        valid.bind(active.not().or(invalidProperties.emptyProperty().and(binding)));
        
        active.addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> ov, Boolean t, Boolean t1) {
                ValidationStatus.this.rootBinder.setValidationRequired();
            }
        });
    }
    
    public void rebind(Collection<? extends BindForm> newBindForms) {
        Validate.notNull(newBindForms);
        valid.unbind();
        
        for (BindForm bindForm : bindForms) {
            if (bindForm.getValidations().contains(validationGroup)) {
                bindForm.getValidationActive(validationGroup).unbind();
            }
        }
        
        List<ReadOnlyBooleanProperty> binds = new ArrayList<>();
        bindForms = newBindForms;

        for (BindForm bindForm : newBindForms) {
            bindForm.addValidationGroup(validationGroup);
            bindForm.getValidationActive(validationGroup).bind(active);
            binds.add(bindForm.getFormValidProperty(validationGroup));
        }

        BooleanArrayBinding binding = new BooleanArrayBinding(BindingMode.AND, binds);
        valid.bind(active.not().or(invalidProperties.emptyProperty().and(binding)));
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
    
    public BooleanProperty activeProperty() {
        return active;
    }
}
