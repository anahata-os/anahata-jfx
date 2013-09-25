package com.anahata.jfx.bind;

import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.bind.converter.Converter;
import com.anahata.jfx.bind.filter.KeystrokeFilter;
import com.anahata.jfx.bind.table.BindTable;
import com.anahata.jfx.bind.table.BindingTableView;
import com.anahata.jfx.binding.BooleanArrayBinding;
import com.anahata.jfx.binding.BooleanArrayBinding.BindingMode;
import com.anahata.jfx.message.JfxMessages;
import com.anahata.util.metamodel.MetaModelProperty;
import com.anahata.util.reflect.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.Map.Entry;
import java.util.*;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.binding.BooleanExpression;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.validation.Validator;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;

/**
 * Manages binding a set of properties from a bean to multiple destination model beans.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Dependent
@Slf4j
public class Binder implements BindForm {
    //== attributes ===================================================================================================
    
    @Inject
    private JfxMessages jfxMessages;
    
    @Inject
    private Validator validator;
    
    private Object controller;
    
    private List<Field> controllerFields;
    
    @Getter(AccessLevel.PACKAGE)
    private Map<Class<?>, TargetBean> targetBeans = new HashMap<>();
    
    private List<Binding> bindings = new ArrayList<>(40);
    
    private Map<Object, Binding> bindingsByNode;
    
    private BooleanProperty formValid = new SimpleBooleanProperty(true);

    private BooleanProperty thisFormValid = new SimpleBooleanProperty(true);
    
    private BooleanProperty globalValid = new SimpleBooleanProperty(true);
    
    private BooleanArrayBinding childValid;
    
    private BooleanProperty formModified = new SimpleBooleanProperty(false);
    
    private BooleanProperty thisFormModified = new SimpleBooleanProperty(false);
    
    private BooleanArrayBinding childModified;
    
    private SetProperty<String> invalidProperties = new SimpleSetProperty<>(FXCollections.observableSet(new HashSet<String>()));
    
    private ObjectProperty<BindingPhase> bindingPhase = new SimpleObjectProperty<>(BindingPhase.INIT);
    
    private final List<BindForm> bindForms = new ArrayList<>();
    
    @Getter
    @Setter
    private boolean block;
    
    @Getter
    @Setter
    private BindForm parentBindForm;
    
    @Getter
    @Setter
    private Binding parentBinding;
    
    private Validations validations;
    
    private BooleanProperty containerErrors = new SimpleBooleanProperty(false);
    
    /** The view which defines the base pane to overlay error messages onto. */
    private View view;
    
    private Map<Binding, View> bindingViews = new HashMap<>();
    
    private Map<Pane, View> subViews = new HashMap<>();
    
    //== initialization ===============================================================================================
    
    public Binder() {
        thisFormValid.bind(invalidProperties.emptyProperty());
    }
    
    //== public methods ===============================================================================================
    
    /**
     * Initialize a controller with target beans.
     * 
     * @param controller The controller. Required.
     */
    public void init(Object controller) {
        Validate.notNull(controller);
        this.controller = controller;
        controllerFields = ReflectionUtils.getAllDeclaredFields(controller.getClass());
        int i = 0;
        
        for (final Field field : controllerFields) {
            BindModel bindModel = field.getAnnotation(BindModel.class);
            
            if (bindModel != null) {
                Validate.validState(ObjectProperty.class.isAssignableFrom(field.getType()),
                        "@BindModel field %s is not an ObjectProperty", field.getName());
                final Class<?>[] genericClasses = ReflectionUtils.getGenericArgs(field);
                Validate.notNull(genericClasses, "Could not find a generic type for the BindModel field %s", field.getName());
                final ObjectProperty targetBean = ReflectionUtils.readField(controller, ObjectProperty.class, field);
                Validate.validState(targetBean != null, "@BindModel field %s is null", field.getName());
                log.debug("Registering target bean: {}", genericClasses[0].getName());
                targetBeans.put(genericClasses[0], new TargetBean(i++, targetBean, bindModel.autoBind()));
            }
            
            BindView bindView = field.getAnnotation(BindView.class);
            
            if (bindView != null) {
                Validate.validState(Pane.class.isAssignableFrom(field.getType()),
                        "@BindView field %s is not a Pane", field.getName());
                Pane pane = ReflectionUtils.readField(controller, Pane.class, field);
                Validate.validState(pane != null, "@BindView field %s is null", field.getName());
                Validate.validState(view == null,
                        "A @BindView has already been defined, use @BindSubView for child views; node={}", pane);
                log.debug("Registering view with pane: {}", pane);
                view = new View(pane);
            }
        }
        
        Validate.validState(!targetBeans.isEmpty(), "At least one target bean is required");
        
        for (final Field field : controllerFields) {
            Bind bind = field.getAnnotation(Bind.class);
            BindTable bindTable = field.getAnnotation(BindTable.class);
            
            Validate.validState(bind == null || bindTable == null,
                    "Both @Bind and @BindTable cannot be declared on the same property: %s", field.getName());
            
            if (bind != null) {
                Validate.validState(!TableView.class.isAssignableFrom(field.getType()),
                        "Property for @Bind cannot be a TableView: %s", field.getName());
                Validate.validState(bind.property() != null && bind.property().length >= 1,
                        "At least one property must be defined for @Bind");
                
                final MetaModelProperty[] mmFields = new MetaModelProperty[bind.property().length];
                
                for (int j = 0; j < bind.property().length; j++) {
                    mmFields[j] = ReflectionUtils.getInstance(bind.property()[j]);
                }
                
                final Class declaringClass = mmFields[0].getDeclaringClass();
                final ObjectProperty<?> targetBean = getTargetBean(declaringClass);
                
                if (bind.mandatory()) {
                    Validate.notNull(targetBean, "Could not find bean for class %s while initialsing controller %s",
                            declaringClass.getName(), controller);
                }
                
                boolean subclass = getPolymorphBean(declaringClass) != null;
                
                if (targetBean != null || subclass) {
                    final Class<? extends Converter> converterClass = bind.converter();
                    final Converter converter = ReflectionUtils.getInstanceIfNotBase(Converter.class, converterClass);
                    final Class<? extends KeystrokeFilter> filterClass = bind.keystrokeFilter();
                    final KeystrokeFilter filter = ReflectionUtils.getInstanceIfNotBase(KeystrokeFilter.class, filterClass);
                    final Object node = ReflectionUtils.readField(controller, Object.class, field);
                    final Class[] args = ReflectionUtils.getGenericArgs(field);
                    final Binding binding = new Binding(this, validator, node, args == null ? null : args[0],
                            targetBean, mmFields, converter, filter, jfxMessages, !subclass || (targetBean != null),
                            bind.readOnly());
                    bindings.add(binding);
                    
                    if (BindForm.class.isAssignableFrom(field.getType())) {
                        final BindForm bindForm = (BindForm)node;
                        bindForm.setParentBindForm(this);
                        bindForm.setParentBinding(binding);
                        bindForms.add(bindForm);
                    }
                }
            } else if (bindTable != null) {
                Validate.validState(TableView.class.isAssignableFrom(field.getType()),
                        "Property for @BindTable must be a TableView: %s", field.getName());
                Validate.validState(bindTable.property() != null && bindTable.property().length >= 1,
                        "At least one property must be defined for @BindTable");
                
                final MetaModelProperty[] mmFields = new MetaModelProperty[bindTable.property().length];
                
                for (int j = 0; j < bindTable.property().length; j++) {
                    mmFields[j] = ReflectionUtils.getInstance(bindTable.property()[j]);
                }
                
                final Class declaringClass = mmFields[0].getDeclaringClass();
                final ObjectProperty<?> targetBean = getTargetBean(declaringClass);
                final TableView tableView = ReflectionUtils.readField(controller, TableView.class, field);
                
                if (bindTable.mandatory()) {
                    Validate.notNull(targetBean, "Could not find bean for class %s while initialsing controller %s",
                            declaringClass.getName(), controller);
                }
                
                boolean subclass = getPolymorphBean(declaringClass) != null;
                BindingTableView bindingTableView = new BindingTableView(tableView, bindTable.tableRow());
                bindingTableView.setParentBindForm(this);
                bindForms.add(bindingTableView);
                final Binding binding = new Binding(this, validator, tableView, null,
                        targetBean, mmFields, null, null, jfxMessages, !subclass || (targetBean != null),
                        true);
                bindingTableView.setParentBinding(binding);
                bindings.add(binding);
            }
            
            // Bind the valid and modified properties to any child BindForm implementations.
            
            if (!bindForms.isEmpty()) {
                final int bindFormsSize = bindForms.size();
                final BooleanExpression[] validArray = new BooleanExpression[bindFormsSize];
                final BooleanExpression[] modifiedArray = new BooleanExpression[bindFormsSize];
                
                for (int j = 0; j < bindFormsSize; j++) {
                    validArray[j] = bindForms.get(j).formValidProperty();
                    modifiedArray[j] = bindForms.get(j).formModifiedProperty();
                }
                
                childValid = new BooleanArrayBinding(BindingMode.AND, validArray);
                childModified = new BooleanArrayBinding(BindingMode.OR, modifiedArray);
                formValid.bind(childValid.and(thisFormValid).and(globalValid));
                formModified.bind(childModified.or(thisFormModified));
            } else {
                formValid.bind(thisFormValid.and(globalValid));
                formModified.bind(thisFormModified);
            }
            
            BindSave bindSave = field.getAnnotation(BindSave.class);

            if (bindSave != null) {
                Button button = ReflectionUtils.readField(controller, Button.class, field);
                JfxUtils.bindStyleClass(button, formValid, null, BindStyles.SAVE_INVALID);
                
                button.addEventFilter(MouseEvent.MOUSE_RELEASED, new EventHandler<Event>() {
                    @Override
                    public void handle(Event event) {
                        if (!formValid.get()) {
                            validate(true);
                            event.consume();
                        }
                    }
                });
            }

            BindRevert bindDiscard = field.getAnnotation(BindRevert.class);

            if (bindDiscard != null) {
                Button button = ReflectionUtils.readField(controller, Button.class, field);
                button.disableProperty().bind(formModified.not());
            }
        }
        
        for (final TargetBean targetBean : targetBeans.values()) {
            targetBean.getTargetBean().addListener(new InvalidationListener() {
                @Override
                public void invalidated(Observable o) {
                    refreshBindings(targetBean);
                    
                    if (targetBean.isAutoBind()) {
                        // FIXME if there are multiple beans, this will redo all of the bindings multiple times
                        bindFromModel();
                    }
                }
            });
        }
        
        // Map controls to bindings.
        
        bindingsByNode = new HashMap<>(bindings.size());
        
        for (Binding binding : bindings) {
            bindingsByNode.put(binding.getNode(), binding);
        }
        
        // Configure child BindForm objects for binding of validation groups.
        
        validations = new ValidationsImpl(bindForms);
        
        bindingPhase.set(BindingPhase.USER_INPUT);
        
        // Setup all BindSubView annotations.
        
        for (final Field field : controllerFields) {
            BindSubView bindSubView = field.getAnnotation(BindSubView.class);
            
            if (bindSubView != null) {
                Validate.validState(Pane.class.isAssignableFrom(field.getType()),
                        "@BindSubView field %s is not a Pane", field.getName());
                Pane pane = ReflectionUtils.readField(controller, Pane.class, field);
                Validate.validState(pane != null, "@BindSubView field %s is null", field.getName());
                View subView = new View(pane);
                subViews.put(pane, subView);
            }
        }
    }
    
    /**
     * Bind model values to the view.
     */
    @Override
    public void bindFromModel() {
        bindingPhase.set(BindingPhase.BIND_FROM_MODEL);
        
        for (Binding binding : bindings) {
            binding.clearMessages();
        }
        
        globalValid.set(true);
        thisFormModified.set(false);
        invalidProperties.clear();
        
        for (Binding binding : bindings) {
            binding.bindFromModel();
        }
        
        validate(false);
        bindingPhase.set(BindingPhase.USER_INPUT);
    }
    
    /**
     * Bind a specific set of nodes.
     * 
     * @param nodes The nodes. Required.
     * @throws NullPointerException If nodes is null.
     */
    public void bindFromModel(Object... nodes) {
        Validate.notNull(nodes);
        bindingPhase.set(BindingPhase.BIND_FROM_MODEL);
        globalValid.set(true);
        
        for (Object node : nodes) {
            Binding binding = bindingsByNode.get(node);
            
            if (binding != null) {
                binding.bindFromModel();
            }
        }
        
        validate(false);
        bindingPhase.set(BindingPhase.USER_INPUT);
    }
    
    /**
     * A property indicating if the form is valid.
     * 
     * @return The form valid property.
     */
    @Override
    public BooleanProperty formValidProperty() {
        return formValid;
    }
    
    /**
     * A property indicating if the form was modified.
     * 
     * @return The form modified property.
     */
    @Override
    public BooleanProperty formModifiedProperty() {
        return formModified;
    }
    
    @Override
    public Map<Node, Binding> getAllNodeBindings() {
        Map<Node, Binding> nodes = new HashMap<>();
        
        for (Binding binding : bindings) {
            if (binding.getNode() instanceof Node) {
                nodes.put((Node)binding.getNode(), binding);
            }
        }
        
        for (BindForm bindForm : bindForms) {
            nodes.putAll(bindForm.getAllNodeBindings());
        }
        
        return nodes;
    }
    
    /**
     * Get the valid property of a property name. Returns null if not found.
     * 
     * @param node The node.
     * @return The valid or invalid property value.
     */
    public BooleanProperty getValidProperty(Object node) {
        Binding binding = bindingsByNode.get(node);
        return binding != null ? binding.validProperty() : null;
    }
    
    /**
     * Get the enabled property of a property name. Returns null if not found.
     * 
     * @param node The node.
     * @return The enabled or disabled property value.
     */
    public BooleanProperty getEnabledProperty(Object node) {
        Binding binding = bindingsByNode.get(node);
        return binding != null ? binding.enabledProperty() : null;
    }
    
    @Override
    public void validate(boolean publishError, Object... excludeNodes) {
        Set<Object> excluded = BindUtils.getAllControllers(excludeNodes);
        
        for (Binding binding : bindings) {
            if (!excluded.contains(binding.getNode())) {
                binding.validate(publishError);
            }
        }
        
        for (BindForm bindForm : bindForms) {
            if (!excluded.contains(bindForm)) {
                bindForm.validate(publishError, excludeNodes);
            }
        }
    }
    
    @Override
    public void bindFromModelExcludingNode(Object node) {
        log.debug("bindFromModelExcludingNode node={}", node);
        Validate.notNull(node);
        
        Set<Object> excluded = BindUtils.getAllControllers(node);
        bindingPhase.set(BindingPhase.BIND_FROM_MODEL);
        
        for (Binding binding : bindings) {
            if (!excluded.contains(binding.getNode())) {
                binding.bindFromModel(node);
            }
        }
        
        validate(false, node);
        bindingPhase.set(BindingPhase.USER_INPUT);
    }
    
    @Override
    public BooleanProperty showContainerErrors() {
        return containerErrors;
    }
    
    @Override
    public void setExcludeNodes(Object... nodes) {
    }
    
    @Override
    public void addValidationGroup(Class<?> validationGroup) {
        validations.addValidationGroup(validationGroup);
    }
    
    @Override
    public void removeValidationGroup(Class<?> validationGroup) {
        validations.removeValidationGroup(validationGroup);
    }

    @Override
    public BooleanProperty getValidationActive(Class<?> validationGroup) {
        return validations.getValidationActive(validationGroup);
    }

    @Override
    public ReadOnlyBooleanProperty getFormValidProperty(Class<?> validationGroup) {
        return validations.getFormValidProperty(validationGroup);
    }
    
    @Override
    public void setValid(String propertyName, Class<?> validationGroup) {
        validations.setValid(propertyName, validationGroup);
    }
    
    @Override
    public void setInvalid(String propertyName, Class<?> validationGroup) {
        validations.setInvalid(propertyName, validationGroup);
    }
    
    @Override
    public Set<Class<?>> getValidations() {
        return validations.getValidations();
    }
    
    public ReadOnlyObjectProperty<BindingPhase> bindingPhaseProperty() {
        return bindingPhase;
    }
    
    public BindingPhase getBindingPhase() {
        return bindingPhase.get();
    }
    
    @Override
    public View getView(Binding binding) {
        if (binding != null) {
            View bindingView = bindingViews.get(binding);
            
            if (bindingView != null) {
                return bindingView;
            }
            
            if (binding.getNode() instanceof Node) {
                Node node = (Node)binding.getNode();
                
                for (View subView : subViews.values()) {
                    if (JfxUtils.isInAncestor(node, subView.getPane())) {
                        return subView;
                    }
                }
            }
        }
        
        if (view != null) {
            return view;
        }
        
        if (parentBindForm != null) {
            return parentBindForm.getView(binding);
        }
        
        throw new IllegalStateException("No View has been set on this binder: " + this);
    }

    @Override
    public void setView(View view, Binding binding) {
        if (binding == null) {
            this.view = view;
        } else {
            bindingViews.put(binding, view);
        }
    }
    
    /**
     * Get the subview for the given pane.
     * 
     * @param pane The pane. Required.
     * @return The subview. Null if not defined.
     * @throws NullPointerException If pane is null.
     */
    public View getSubView(Pane pane) {
        Validate.notNull(pane);
        return subViews.get(pane);
    }
    
    //== package methods ==============================================================================================
    
    void setValid(String propertyName) {
        invalidProperties.remove(propertyName);
    }

    void setInvalid(String propertyName) {
        invalidProperties.add(propertyName);
    }
    
    void setGlobalValid() {
        globalValid.set(true);
    }
    
    void setGlobalInvalid() {
        globalValid.set(false);
    }
    
    void setFormModified(Binding binding) {
        if (bindingPhase.get() == BindingPhase.USER_INPUT) {
            thisFormModified.set(true);
        }
        
        bindFromModelExcludingBinding(binding);
        getBaseBinder().refreshSubViewValid();
    }
    
    void resetFormModified() {
        thisFormModified.set(false);
    }
    
    //== private methods ==============================================================================================
    
    private Binder getBaseBinder() {
        Binder current = this;
        BindForm parent = getParentBindForm();
        
        while (parent != null) {
            if (parent instanceof Binder) {
                current = (Binder)parent;
            }
            
            parent = parent.getParentBindForm();
        }
        
        Validate.validState(current instanceof Binder, "Could not find the base binder");
        return current;
    }
    
    private void refreshSubViewValid() {
        for (View subView : subViews.values()) {
            List<Node> nodes = JfxUtils.getAllNodes(subView.getPane());
            Map<Node, Binding> binds = getAllNodeBindings();
            subView.setValid(true);
            
            for (Node node : nodes) {
                Binding binding = binds.get(node);
                
                if (binding != null && !binding.getValid().get()) {
                    subView.setValid(false);
                    break;
                }
            }
        }
    }
    
    private void bindFromModelExcludingBinding(Binding excludeBinding) {
        log.debug("bindFromModelExcludingBinding: ENTRY excludeBinding.propertyName={}",
                excludeBinding != null ? excludeBinding.getPropertyName() : "{null}");
        
        if (parentBindForm != null) {
            parentBindForm.bindFromModelExcludingNode(controller);
        }
        
        bindingPhase.set(BindingPhase.BIND_FROM_MODEL);
        globalValid.set(true);
        
        for (Binding binding : bindings) {
            if (!binding.equals(excludeBinding)) {
                binding.bindFromModel();
            }
        }
        
        validateExcludingBinding(false, excludeBinding);
        bindingPhase.set(BindingPhase.USER_INPUT);
    }
    
    private void validateExcludingBinding(boolean publishError, Binding excludeBinding) {
        for (Binding binding : bindings) {
            if (!excludeBinding.equals(binding)) {
                binding.validate(publishError);
            }
        }
        
        for (BindForm bindForm : bindForms) {
            if (!excludeBinding.getNode().equals(bindForm)) {
                bindForm.validate(publishError);
            }
        }
    }
    
    /**
     * Refresh target beans to check the runtime type which may have been updated.
     */
    private void refreshBindings(TargetBean targetBean) {
        Object bean = targetBean.targetBean.get();
        
        if (bean != null) {
            // Modify the class associated with the mapping.
            
            for (Entry<Class<?>, TargetBean> entry : targetBeans.entrySet()) {
                if (entry.getValue().equals(targetBean)) {
                    targetBeans.remove(entry.getKey());
                    targetBeans.put(bean.getClass(), targetBean);
                    break;
                }
            }
            
            for (Binding binding : bindings) {
                ObjectProperty<?> tb = getTargetBean(binding.getBeanClass());
                binding.setEnabled(tb != null);
                binding.setTargetBean(tb);
            }
        }
    }
    
    /**
     * Given the declaring model class of a bound property, get the model bean being bound to if it is the same class
     * or a superclass.
     * 
     * @param declaringClass The declaring model class.
     * @return The target bean, or null if not found.
     */
    private ObjectProperty<?> getTargetBean(Class<?> declaringClass) {
        for (Entry<Class<?>, TargetBean> entry : targetBeans.entrySet()) {
            if (declaringClass.isAssignableFrom(entry.getKey())) {
                return entry.getValue().getTargetBean();
            }
        }
        
        return null;
    }
    
    /**
     * Given the declaring model class of a bound property, get the model bean that it can possibly bind to, if that
     * bean is the same class or a subclass. This is used in the situation where a bind model can possibly be a base
     * class, but the runtime implementation is a subclass.
     * 
     * @param declaringClass The declaring model class.
     * @return The target bean, or null if not found.
     */
    private TargetBean getPolymorphBean(Class<?> declaringClass) {
        for (Entry<Class<?>, TargetBean> entry : targetBeans.entrySet()) {
            if (entry.getKey().isAssignableFrom(declaringClass)) {
                return entry.getValue();
            }
        }
        
        return null;
    }

    //== private classes ==============================================================================================
    
    @AllArgsConstructor
    @EqualsAndHashCode(of = "id")
    @Getter
    static class TargetBean {
        private int id;
        
        private ObjectProperty<?> targetBean;
        
        private boolean autoBind;
    }
    
    public static enum BindingPhase {
            INIT,
            BIND_FROM_MODEL,
            USER_INPUT,
            BIND_TO_MODEL;
    }
}
