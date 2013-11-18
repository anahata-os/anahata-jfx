package com.anahata.jfx.bind.table;

import com.anahata.jfx.bind.*;
import com.anahata.util.metamodel.MetaModelProperty;
import com.anahata.util.metamodel.MetaModelUtils;
import com.anahata.util.reflect.AnahataPropertyUtils;
import com.anahata.util.reflect.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.*;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.TableRow;
import javax.annotation.PostConstruct;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.NestedNullException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * Support for binding to a TableView row.
 *
 * @param <T> The model type.
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Slf4j
public abstract class BindingTableRow<T> extends TableRow<T> implements BindForm {
    //== attributes ===================================================================================================
    /**
     * Binder.
     */
    @Inject
    @Getter(AccessLevel.PROTECTED)
    private Binder binder;

    /**
     * Custom form valid property.
     */
    private BooleanProperty formValid = new SimpleBooleanProperty(true);

    /**
     * Custom form modified property.
     */
    private BooleanProperty formModified = new SimpleBooleanProperty(false);

    /**
     * Use this to track if binding should be called.
     */
    private BooleanProperty hasValue = new SimpleBooleanProperty(false);

    /**
     * Binding target (node or jfx property) defined for each column.
     */
    private Map<String, Object> targets = new HashMap<>();

    /**
     * For each column, a property path for fetching the value.
     */
    private Map<String, String> columnFields = new HashMap<>();

    /**
     * Keep track of the valid status of each validation group, as we have other criteria.
     */
    private Map<Class<?>, BooleanProperty> valids = new HashMap<>();

    /**
     * The parent BindingTableView.
     */
    @Getter(AccessLevel.PROTECTED)
    @Setter(AccessLevel.PACKAGE)
    private BindingTableView bindingTableView;

    //== initialization ===============================================================================================
    @PostConstruct
    public void initBindingTableRow() {
        binder.init(this);
        formValid.bind(binder.formValidProperty().or(hasValue.not()));
        formModified.bind(binder.formModifiedProperty().and(hasValue));

        // Store all columns.
        final List<Field> fields = ReflectionUtils.getAllDeclaredFields(getClass());

        for (Field field : fields) {
            BindTableColumn column = field.getAnnotation(BindTableColumn.class);

            if (column != null) {
                Validate.validState(StringUtils.isNotBlank(column.id()),
                        "An id must be provided for @BindTableColumn for field %s on object %s",
                        field.getName(), getClass().getName());
                Object target = ReflectionUtils.readField(this, Object.class, field);
                targets.put(column.id(), target);

                // Obtain binding information to work out model field to fetch.

                Bind bind = field.getAnnotation(Bind.class);
                Validate.validState(bind != null, "@Bind missing with @BindTableColumn for field %s on object %s",
                        field.getName(), getClass().getName());
                final MetaModelProperty[] mmFields = new MetaModelProperty[bind.property().length];

                for (int j = 0; j < bind.property().length; j++) {
                    mmFields[j] = ReflectionUtils.getInstance(bind.property()[j]);
                }

                final String path = MetaModelUtils.getNestedPropertyName(mmFields);
                columnFields.put(column.id(), path);
            }
        }
        postInit();
    }

    //== BindForm =====================================================================================================
    @Override
    public BindForm getParentBindForm() {
        return binder.getParentBindForm();
    }

    @Override
    public void setParentBindForm(BindForm parentBindForm) {
        binder.setParentBindForm(parentBindForm);
    }

    @Override
    public Binding getParentBinding() {
        return binder.getParentBinding();
    }

    @Override
    public void setParentBinding(Binding parentBinding) {
        binder.setParentBinding(parentBinding);
    }

    @Override
    public View getView(Binding binding) {
        return binder.getView(binding);
    }

    @Override
    public void setView(View view, Binding binding) {
        binder.setView(view, binding);
    }

    @Override
    public void resetFormModified() {
        binder.resetFormModified();
    }
    
    @Override
    public void bindFromModel() {
        if (isHasValue()) {
            binder.bindFromModel();
        }
    }

    @Override
    public void bindFromModelExcludingNode(Object node) {
        if (isHasValue()) {
            binder.bindFromModelExcludingNode(node);
        }
    }

    @Override
    public void validate(boolean publishError, Object... excludeNodes) {
        if (isHasValue()) {
            binder.validate(publishError, excludeNodes);
        }
    }

    @Override
    public Map<Node, Binding> getAllNodeBindings() {
        if (isHasValue()) {
            return binder.getAllNodeBindings();
        }

        return Collections.emptyMap();
    }

    @Override
    public BooleanProperty formValidProperty() {
        return formValid;
    }

    @Override
    public BooleanProperty formModifiedProperty() {
        return formModified;
    }

    @Override
    public BooleanProperty showContainerErrors() {
        return binder.showContainerErrors();
    }

    @Override
    public void setExcludeNodes(Object... nodes) {
    }

    //== Validations ==================================================================================================
    @Override
    public void addValidationGroup(Class<?> validationGroup) {
        binder.addValidationGroup(validationGroup);

        if (!valids.containsKey(validationGroup)) {
            final SimpleBooleanProperty valid = new SimpleBooleanProperty(true);
            valids.put(validationGroup, valid);
            valid.bind(binder.getFormValidProperty(validationGroup).or(hasValue.not()));
        }
    }

    @Override
    public void removeValidationGroup(Class<?> validationGroup) {
        binder.removeValidationGroup(validationGroup);

        if (valids.containsKey(validationGroup)) {
            valids.get(validationGroup).unbind();
            valids.remove(validationGroup);
        }
    }

    @Override
    public BooleanProperty getValidationActive(Class<?> validationGroup) {
        return binder.getValidationActive(validationGroup);
    }

    @Override
    public ReadOnlyBooleanProperty getFormValidProperty(Class<?> validationGroup) {
        Validate.notNull(validationGroup);
        Validate.validState(valids.containsKey(validationGroup),
                "The validation group %s has not been set in this class", validationGroup.getSimpleName());
        return valids.get(validationGroup);
    }

    @Override
    public void setValid(String propertyName, Class<?> validationGroup) {
        binder.setValid(propertyName, validationGroup);
    }

    @Override
    public void setInvalid(String propertyName, Class<?> validationGroup) {
        binder.setInvalid(propertyName, validationGroup);
    }

    @Override
    public Set<Class<?>> getValidations() {
        return binder.getValidations();
    }

    //== public methods ===============================================================================================
    /**
     * Determine if this row has a value.
     *
     * @return true if it has a value, false if not.
     */
    public boolean isHasValue() {
        return hasValue.get();
    }

    /**
     * Get a JavaFX node given a column id.
     *
     * @param columnId The column id.
     * @return The node, or null if not found.
     */
    public final Object getTarget(String columnId) {
        return targets.get(columnId);
    }

    /**
     * Get a model value of a given model for a column id. This uses a passed in model since it is called from a
     * CellValueFactory which only has access to the model.
     *
     * @param model    The model.
     * @param columnId The column id.
     * @return The model value.
     */
    public final Object getModelValue(Object model, String columnId) {

        try {
            return AnahataPropertyUtils.getProperty(model, columnFields.get(columnId));
        } catch (NestedNullException e) {
            return null;
        }
    }

    /**
     * The model property.
     *
     * @return The model property.
     */
    public abstract ObjectProperty<T> modelProperty();

    /**
     * Get the model.
     *
     * @return The model.
     */
    public T getModel() {
        return modelProperty().getValue();
    }

    //== package methods ==============================================================================================
    /**
     * Get all defined column id's.
     *
     * @return The column id's.
     */
    final Set<String> getColumnIds() {
        return targets.keySet();
    }

    //== package methods ==============================================================================================
    void setHasValue(boolean hasValue) {
        this.hasValue.set(hasValue);
    }

    //== protected methods ============================================================================================
    @Override
    protected final void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        hasValue.set(item != null && !empty);

        if (hasValue.get()) {
            modelProperty().setValue(item);
            getBinder().bindFromModel();
        } else {
            modelProperty().setValue(null);
        }

        updateItem();
    }

    /**
     * Overridable updateItem, with a default noop implementation. This is called after the full state of the row has
     * been set, i.e. the model has been set, or nulled out, and hasValue has been set.
     */
    protected void updateItem() {
    }

    /**
     * Callback method invoked after binder has been initialized.
     */
    protected void postInit() {
    }
}
