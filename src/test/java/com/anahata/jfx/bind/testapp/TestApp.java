package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.anahata.jfx.test.TestProperties;
import com.anahata.util.cdi.Cdi;
import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import static com.anahata.jfx.test.TestJfxUtils.*;
import static javafx.application.Application.*;

/**
 * A test application for JavaFX binding.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class TestApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        TestProperties.getProps().setProperty("anahatajfx.message.growl.fadein.millis", "100");
        TestProperties.getProps().setProperty("anahatajfx.message.growl.fadeout.millis", "100");
        TestProperties.getProps().setProperty("anahatajfx.message.growl.pause.millis", "100");
        TestProperties.getProps().setProperty("anahatajfx.icon.delete", "delete.png");
        TestProperties.getProps().setProperty("anahatajfx.css.readonly", "readonly.css");
        
        stage.setWidth(1000);
        stage.setHeight(800);
        
        TabPane tabPane = new TabPane();
        tab(tabPane, "Disabled Processing", createDisabledTab());
        tab(tabPane, "Validation", createValidationTab());
        tab(tabPane, "Table Binding", Cdi.get(TableController.class).getVbox());
        tab(tabPane, "AutoCompleteComboBox", createComboTab());
        
        Scene scene = new Scene(tabPane);
        stage.setScene(scene);
        stage.show();
    }
    
    private VBox createDisabledTab() {
        VBox vbox = new VBox(8);
        vbox.setPadding(new Insets(8, 8, 8, 8));
        
        // Actions
        
        HBox actions = new HBox(8);
        
        ToggleButton enabled = new ToggleButton("Enabled");
        enabled.setSelected(true);
        actions.getChildren().add(enabled);
        
        ToggleButton readOnlyCss = new ToggleButton("Read Only CSS");
        actions.getChildren().add(readOnlyCss);
        
        ToggleButton readOnly = new ToggleButton("Read Only");
        actions.getChildren().add(readOnly);
        
        ToggleButton disableText = new ToggleButton("Disable Text");
        actions.getChildren().add(disableText);
        
        vbox.getChildren().add(actions);
        
        // Controls
        
        HBox controls = new HBox(8);
        
        final Button button = new Button("Button");
        controls.getChildren().add(button);
        
        final Hyperlink hyperlink = new Hyperlink("Test Link");
        controls.getChildren().add(hyperlink);
        
        final Label label = new Label("Label:");
        controls.getChildren().add(label);
        
        final TextField textField = new TextField("Some text");
        controls.getChildren().add(textField);
        
        final ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().add("First");
        comboBox.getItems().add("Second");
        comboBox.setValue("First");
        controls.getChildren().add(comboBox);
        
        final ChoiceBox<String> choiceBox = new ChoiceBox<>();
        choiceBox.getItems().add("First");
        choiceBox.getItems().add("Second");
        choiceBox.setValue("First");
        controls.getChildren().add(choiceBox);
        
        vbox.getChildren().add(controls);
        
        // Other
        
        controls.disableProperty().bind(enabled.selectedProperty().not());
        JfxUtils.bindStylesheet(vbox, readOnlyCss.selectedProperty(), "/css/readonly.css");
        textField.disableProperty().bind(disableText.selectedProperty());
        
        readOnly.selectedProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> ov, Boolean t, Boolean t1) {
                if (t1) {
                    button.setDisable(true);
                    textField.setDisable(true);
                    comboBox.setDisable(true);
                } else {
                    button.setDisable(false);
                    textField.setDisable(false);
                    comboBox.setDisable(false);
                }
            }
        });
        
        return vbox;
    }
    
    private VBox createValidationTab() {
        PersonController controller = Cdi.get(PersonController.class);
        return controller.getVbox();
    }
    
    private Pane createComboTab() {
        String[] items = new String[]{
            "auto",
            "test",
            "combo"
        };
        
        AutoCompleteComboBox<String> combo = new AutoCompleteComboBox<>();
        combo.setItems(FXCollections.<String>observableArrayList(items));
        //
        StackPane sp = new StackPane();
        sp.getChildren().add(combo);
        return sp;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
