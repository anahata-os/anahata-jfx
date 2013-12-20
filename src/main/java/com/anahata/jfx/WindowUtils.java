package com.anahata.jfx;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.Validate;

/**
 * Window utilities.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WindowUtils {
    /**
     * Configure a window to be centered to an owner window.
     * 
     * @param window The window to be centered. Required.
     * @param owner  The owner window. Required.
     * @throws NullPointerException If any arg is null.
     */
    public static void centerToOwner(final Window window, final Window owner) {
        Validate.notNull(window);
        Validate.notNull(owner);
        
        // Center the dialog to the parent, which can be on multiple monitors. The default centering only displays
        // on the primary monitor.

        final DoubleProperty x = new SimpleDoubleProperty();
        final DoubleProperty y = new SimpleDoubleProperty();

        x.addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                window.setX(newValue.doubleValue());
            }
        });

        y.addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                window.setY(newValue.doubleValue());
            }
        });

        window.setOnShowing(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent t) {
                x.unbind();
                x.bind(owner.xProperty().add(owner.widthProperty().subtract(window.widthProperty()).divide(2)));
                y.unbind();
                y.bind(owner.yProperty().add(owner.heightProperty().subtract(window.heightProperty()).divide(2)));
            }
        });

        window.setOnHidden(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent t) {
                x.unbind();
                y.unbind();
            }
        });
    }
}
