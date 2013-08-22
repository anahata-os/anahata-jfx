package com.anahata.jfx.scene.control;

import com.anahata.util.cdi.Cdi;
import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.bind.BindForm;
import com.anahata.jfx.bind.BindingController;
import java.io.IOException;
import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import lombok.Getter;

/**
 * A base VBox-based FXML control, integrated with CDI.
 *
 * @param <T> The controller type.
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public abstract class FxmlVBoxControl<T extends BindingController> extends VBox implements BindForm {
    @Getter
    private final T controller;
    
    /**
     * Constructor.
     * 
     * @param fxml            The FXML to load.
     * @param controllerClass The controller class.
     */
    protected FxmlVBoxControl(String fxml, Class<T> controllerClass) {
        FXMLLoader loader = JfxUtils.load(fxml);
        loader.setRoot(this);
        controller = Cdi.get(controllerClass);
        loader.setController(controller);
        
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    @Override
    public BooleanProperty formValidProperty() {
        return controller.getBinder().formValidProperty();
    }

    @Override
    public BooleanProperty formModifiedProperty() {
        return controller.getBinder().formModifiedProperty();
    }

    @Override
    public void validate(boolean publishError) {
        controller.getBinder().validate(publishError);
    }
    
    @Override
    public void bindFromModel() {
        controller.getBinder().bindFromModel();
    }
}
