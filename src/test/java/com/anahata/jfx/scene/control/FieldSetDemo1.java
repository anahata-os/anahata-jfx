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
        root = new HBox();
        scene = new Scene(root, DEFAULT_APP_WIDTH, DEFAULT_APP_HEIGHT);
        scene.getStylesheets().add("com/anahata/jfx/scene/control/" + getClass().getSimpleName() + ".css");
        stage.setScene(scene);

        buildGUI();

        stage.centerOnScreen();
        stage.show();
    }

    private void buildGUI() {
        FieldSet left = buildFieldSet("left");
        left.getStyleClass().add("left-field-set");
        //
        FieldSet center = buildFieldSet("center");
        center.getStyleClass().add("center-field-set");
        //
        FieldSet right = buildFieldSet("right");
        right.getStyleClass().add("right-field-set");
        //
        root.getChildren().addAll(left, center, right);
    }

    private FieldSet buildFieldSet(String title) {
        Button button = new Button(title + " content");
        StackPane sp = new StackPane();
//        sp.getChildren().add(button);
        sp.setStyle("-fx-border-color: red;");
        FieldSet fs = new FieldSet();
        fs.setTitle(new Text(title));
        fs.setTitle(null);
//        fs.setContent(null);
        fs.setContent(button);
//        fs.setPrefSize(500, 500);
//        fs.setMaxSize(500, 500);
        return fs;
    }
}
