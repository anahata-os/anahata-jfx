package com.anahata.jfx.bind;

import javafx.application.Application;
import javafx.stage.Stage;
import static javafx.application.Application.*;

/**
 * A test application for JavaFX binding.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class TestApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setWidth(700);
        stage.setHeight(500);
        
        
        
        stage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
