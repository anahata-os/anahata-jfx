package com.anahata.jfx.bind;

import com.anahata.jfx.binding.BooleanArrayBinding;
import com.anahata.jfx.binding.BooleanArrayBinding.BindingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Pane;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.Validate;

/**
 * A view defines a base screen of information.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@NoArgsConstructor
public class View {
    /** The base pane for the view. */
    @Getter
    @Setter
    private Pane pane;
    
    /** Bindings within this view. */
    private Set<Binding> bindings = new HashSet<>();
    
    private BooleanProperty valid = new SimpleBooleanProperty();
    
    public View(Pane pane) {
        this.pane = pane;
    }
    
    public ReadOnlyBooleanProperty validProperty() {
        return valid;
    }
    
    public boolean isValid() {
        return valid.get();
    }
    
    public void addBinding(Binding binding) {
        Validate.notNull(binding);
        bindings.add(binding);
        refreshBindings();
    }
    
    public void removeBinding(Binding binding) {
        Validate.notNull(binding);
        bindings.remove(binding);
        refreshBindings();
    }
    
    private void refreshBindings() {
        valid.unbind();
        
        if (bindings.isEmpty()) {
            valid.set(true);
        } else {
            List<BooleanProperty> valids = new ArrayList<>(bindings.size());

            for (Binding currBinding : bindings) {
                valids.add(currBinding.validProperty());
            }

            BooleanArrayBinding bab = new BooleanArrayBinding(BindingMode.AND, valids);
            valid.bind(bab);
        }
    }
}
