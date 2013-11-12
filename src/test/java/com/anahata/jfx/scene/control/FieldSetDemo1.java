/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.anahata.jfx.scene.control;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetDemo1 extends Application {

    private static final double DEFAULT_APP_WIDTH = 600;
    private static final double DEFAULT_APP_HEIGHT = 600;
    private Stage stage;
    private Pane root;
    private Scene scene;
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(FieldSetDemo1.class);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        stage.setTitle(getClass().getSimpleName());
        //
        root = new StackPane();
        scene = new Scene(root, DEFAULT_APP_WIDTH, DEFAULT_APP_HEIGHT);
        stage.setScene(scene);
        
        buildUI();
        
        stage.centerOnScreen();
        stage.show();
    }
    
    private void buildUI() {
        Button button = new Button("content");
        StackPane sp = new StackPane();
//        sp.setMaxSize(500, 400);
//        sp.setPrefSize(500, 400);
        sp.getChildren().add(button);
        sp.setStyle("-fx-border-color: red;");
        FieldSetControl fs = new FieldSetControl(new Text("Title Test"), sp);
        fs.setPrefSize(500, 500);
        fs.setMaxSize(500, 500);
        root.getChildren().add(fs);        
    }
    
}
