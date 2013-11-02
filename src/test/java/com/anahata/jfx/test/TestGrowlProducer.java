package com.anahata.jfx.test;

import com.anahata.jfx.message.GrowlParent;
import javafx.scene.layout.Pane;
import javax.enterprise.inject.Produces;
import lombok.Getter;
import lombok.Setter;

/**
 * Growl producer for tests.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class TestGrowlProducer {
    @Getter
    @Setter
    private static Pane pane;
    
    @Produces
    @GrowlParent
    public Pane getGrowlParent() {
        return pane;
    }
}
