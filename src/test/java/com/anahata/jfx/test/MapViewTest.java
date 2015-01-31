/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.test;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.lodgon.openmapfx.core.MapView;

/**
 * Test application to check the functionality of the MapView control.
 *
 * @author sai.dandem
 */
public class MapViewTest extends Application {
    private StackPane root;

    private Scene scene;

    private Stage stage;

    private MapView mapView;

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.stage = primaryStage;
        root = new StackPane();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        configureMap();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }

    private void configureMap() throws Exception {
        MapView mapView = new MapView();
        root.getChildren().add(mapView);
    }
}
