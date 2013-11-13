/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.anahata.jfx.scene.control;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetControlDemo1 extends Application {

    private static final double DEFAULT_APP_WIDTH = 600;
    private static final double DEFAULT_APP_HEIGHT = 600;
    private Stage stage;
    private Pane root;
    private Scene scene;
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(FieldSetControlDemo1.class);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        stage.setTitle(getClass().getSimpleName());
        //
        root = new HBox();
        scene = new Scene(root, DEFAULT_APP_WIDTH, DEFAULT_APP_HEIGHT);
        scene.getStylesheets().add("com/anahata/jfx/scene/control/" + getClass().getSimpleName() + ".css");
        stage.setScene(scene);
        
        buildGUI();
        
        stage.centerOnScreen();
        stage.show();
    }
    
    private void buildGUI() {
        FieldSetControl left = buildFieldSet("left");
        left.getStyleClass().add("left-field-set");
        //
        FieldSetControl center = buildFieldSet("center");
        center.getStyleClass().add("center-field-set");
        //
        FieldSetControl right = buildFieldSet("right");
        right.getStyleClass().add("right-field-set");
        //
        root.getChildren().addAll(left, center, right);
    }
    
    private FieldSetControl buildFieldSet(String title) {
        Button button = new Button(title + " content");
        StackPane sp = new StackPane();
        sp.getChildren().add(button);
        sp.setStyle("-fx-border-color: red;");
        FieldSetControl fs = new FieldSetControl(new Text(title), sp);
        fs.setPrefSize(500, 500);
        fs.setMaxSize(500, 500);
        return fs;      
    }            
}
