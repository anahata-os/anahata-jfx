package com.anahata.jfx.scene.control;

import com.anahata.jfx.DelegatingControl;
import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.bind.BindForm;
import com.anahata.jfx.bind.nodemodel.NodeModel;
import com.anahata.jfx.binding.BooleanArrayBinding;
import com.anahata.jfx.binding.BooleanArrayBinding.BindingMode;
import com.anahata.jfx.collections.DeltaListChangeListener;
import java.util.List;
import javafx.beans.binding.BooleanExpression;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

/**
 * Displays a list of items providing binding.
 *
 * @param <C> The type of the control for each row of the list.
 * @param <M> The type of the model class in the list.
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Slf4j
public abstract class BindingList<C extends Node & BindForm, M> extends VBox
        implements BindForm, NodeModel<BindingList, SimpleListProperty<M>> {
    //== attributes ===================================================================================================
    
    private BooleanProperty formValid = new SimpleBooleanProperty(true);

    private BooleanProperty formModified = new SimpleBooleanProperty(false);

    private BooleanArrayBinding childValid = new BooleanArrayBinding(BindingMode.AND);

    private BooleanArrayBinding childModified = new BooleanArrayBinding(BindingMode.OR);

    private SimpleListProperty<M> items;

    private BooleanProperty showDeleted = new SimpleBooleanProperty(false);
    
    @Getter
    @Setter
    private boolean autoFocus = true;
    
    @Setter
    private BindForm parentBindForm = null;
    
    //== constructor ==================================================================================================
    
    protected BindingList() {
        ObservableList<M> observableList = FXCollections.observableArrayList();
        items = new SimpleListProperty<>(observableList);

        items.addListener(new DeltaListChangeListener<M>() {
            @Override
            public void onChanged(List<M> added, List<M> removed, List<M> updated) {
                // Remove first.
                
                for (M item : removed) {
                    removeChild(item);
                }
                
                // Add.
                
                for (M item : added) {
                    createControl(item);
                }
                
                // Rebind modified entries.
                
                for (M item : updated) {
                    bindFromModelChild(item);
                }
                
                rebind();
            }
        });
    }

    //== public methods ===============================================================================================
    
    /**
     * Add a new item.
     */
    public void addItem() {
        items.add(createModel());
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
    public void validate(boolean publishError) {
        for (Node node : getChildren()) {
            @SuppressWarnings("unchecked")
            final C control = (C)node;
            control.validate(publishError);
        }
    }
    
    @Override
    public void bindFromModel() {
        for (Node node : getChildren()) {
            @SuppressWarnings("unchecked")
            final C control = (C)node;
            control.bindFromModel();
        }
    }
    
    @Override
    public void bindFromModelExcludingNode(Object excludeNode) {
        if (parentBindForm != null) {
            parentBindForm.bindFromModelExcludingNode(this);
        }
        
        for (Node node : getChildren()) {
            Object controller = node instanceof DelegatingControl ? ((DelegatingControl)node).getController() : null;
            
            if (excludeNode != controller && excludeNode != node) {
                @SuppressWarnings("unchecked")
                final C control = (C)node;
                control.bindFromModelExcludingNode(excludeNode);
            }
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public SimpleListProperty<M> getNodeModelValueProperty(BindingList node) {
        return node.valueProperty();
    }

    public SimpleListProperty<M> valueProperty() {
        return items;
    }
    
    public BooleanProperty showDeletedProperty() {
        return showDeleted;
    }
    
    //== abstract methods =============================================================================================
    
    /**
     * Create a new model instance.
     * 
     * @return The model instance.
     */
    protected abstract M createModel();
    
    /**
     * Create a new control instance.
     * 
     * @param modelValue  The model value for the control.
     * @param showDeleted The property controlling whether to show a deleted item.
     * @return The control instance.
     */
    protected abstract C createControl(M modelValue, BooleanProperty showDeleted);
    
    /**
     * Get the model value from a control.
     * 
     * @param control The control.
     * @return The model value.
     */
    protected abstract M getModelValue(C control);
    
    //== protected methods ============================================================================================
    
    /**
     * Unbind a control. By default this does nothing, and can be overridden to do the unbinding.
     * 
     * @param control The control.
     */
    protected void unbind(C control) {
    }
    
    //== private methods ==============================================================================================
    
    private void rebind() {
        final ObservableList<Node> children = getChildren();
        final int arraySize = children.size();
        final BooleanExpression[] validArray = new BooleanExpression[arraySize];
        final BooleanExpression[] modifiedArray = new BooleanExpression[arraySize];

        for (int i = 0; i < arraySize; i++) {
            @SuppressWarnings("unchecked")
            C control = (C)children.get(i);
            validArray[i] = control.formValidProperty();
            modifiedArray[i] = control.formModifiedProperty();
        }

        // TODO Need to clean up memory? It appears we don't have to.
        childValid = new BooleanArrayBinding(BindingMode.AND, validArray);
        childModified = new BooleanArrayBinding(BindingMode.OR, modifiedArray);
        formValid.bind(childValid);
        formModified.bind(childModified);
    }

    private C createControl(M modelValue) {
        C control = createControl(modelValue, showDeleted);
        control.setParentBindForm(this);
        getChildren().add(control);
        
        if (autoFocus) {
            JfxUtils.focus(control);
        }
        
        return control;
    }
    
    private void removeChild(M modelValue) {
        for (Node node : getChildren()) {
            @SuppressWarnings("unchecked")
            final C control = (C)node;
            M controlValue = getModelValue(control);
            
            if (ObjectUtils.equals(modelValue, controlValue)) {
                unbind(control);
                getChildren().remove(node);
                break;
            }
        }
    }
    
    private void bindFromModelChild(M modelValue) {
        for (Node node : getChildren()) {
            @SuppressWarnings("unchecked")
            final C control = (C)node;
            M controlValue = getModelValue(control);
            
            if (ObjectUtils.equals(modelValue, controlValue)) {
                control.bindFromModel();
                break;
            }
        }
    }
}
