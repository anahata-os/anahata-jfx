package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.scene.control.AutoCompleteComboBox;
import com.anahata.jfx.scene.control.AutoCompleteComboBox.DataFilter;
import com.anahata.jfx.test.TestProperties;
import com.anahata.util.cdi.Cdi;
import javafx.application.Application;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import static com.anahata.jfx.test.TestJfxUtils.*;
import static javafx.application.Application.*;

/**
 * A test application for JavaFX binding.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Slf4j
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
        tab(tabPane, "Validation And Bindings", createValidationTab());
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
            "1",
            null,
            "2",
            "3",
            "4",
            "5",
            "6",
            "7",
            "8",
            "9",
            "10",
            "auto",
            "test",
            "tea",
            "teb",
            "tec",
            "ted",
            "tesa",
            "combo"
//            "combo combo combo combo combo combo combo combo combo combo "
        };
        //
        InvalidationListener valueListener = new InvalidationListener() {

            @Override
            public void invalidated(Observable o) {
                log.debug("observable= " + o);
            }
        };
        //
        AutoCompleteComboBox<String> combo = new AutoCompleteComboBox<>();
        combo.setItems(FXCollections.<String>observableArrayList(items));
        combo.setVisibleRowCount(4);
        combo.valueProperty().addListener(valueListener);
        //
        final AutoCompleteComboBox<Integer> intCombo = new AutoCompleteComboBox<>();
        intCombo.setItems(FXCollections.observableArrayList(
                1,
                10,
                111,
                112,
                1112,
                1111,
                1113,
                2,
                22,
                29,
                3,
                30,
                300,
                3_000,
                30_000
        ));
        intCombo.valueProperty().addListener(valueListener);
        intCombo.setPromptText("type a number");
        //
//        intCombo.focusedProperty().addListener(new InvalidationListener() {
//
//            @Override
//            public void invalidated(Observable o) {
//                log.debug("focus invalidated= {}, value= {}", intCombo, intCombo.isFocused());                
//            }
//        });
//        intCombo.focusedProperty().addListener(new ChangeListener<Boolean>() {
//
//            @Override
//            public void changed(
//                    ObservableValue<? extends Boolean> ov, Boolean oldValue, Boolean newValue) {
//                log.debug("focus changed oldValue= {}, newValue= {}", oldValue, newValue);
//            }
//        });
        //
        AutoCompleteComboBox<Model> modelCombo = new AutoCompleteComboBox<>();
        modelCombo.setItems(FXCollections.<Model>observableArrayList(
                new Model("test title"),
                new Model("title2"),
                new Model("tiabc")
        ));
        
        modelCombo.setCellFactory(new Callback<ListView<Model>, ListCell<Model>>() {

            @Override
            public ListCell<Model> call(ListView<Model> p) {
                return new ListCell<Model>() {

                    @Override
                    protected void updateItem(Model item, boolean empty) {
                        super.updateItem(item, empty);
                        if (item != null && !empty) {
                            setText(item.getTitle());
                        }
                    }
                };
            }
        });

        modelCombo.setDataFilter(new DataFilter<Model>() {

            @Override
            public boolean matches(Model item, String text) {
                return StringUtils.startsWithIgnoreCase(item.title, text);
            }
        });
        modelCombo.valueProperty().addListener(valueListener);
        //
        ComboBox<String> normalCombo = new ComboBox<>(FXCollections.observableArrayList(items));
        normalCombo.setEditable(true);
        normalCombo.setStyle("-fx-border-color:blue;");             
        //
        
        //
        VBox vb = new VBox(10);
        vb.setAlignment(Pos.CENTER);
        vb.getChildren().addAll(
                createLabeledCombo("String AutoCombo", combo),
                createLabeledCombo("Integer AutoCombo", intCombo),
                createLabeledCombo("Model AutoCombo", modelCombo),
                createLabeledCombo("Normal JFX Combo", normalCombo)
        );

        //
        StackPane sp = new StackPane();
        sp.setAlignment(Pos.CENTER);
        sp.getChildren().addAll(vb);
        return sp;
    }
    
    private HBox createLabeledCombo(String title, ComboBoxBase<?> combo) {
        HBox hb = new HBox(10);
        hb.setAlignment(Pos.CENTER);
        Label label = new Label(title);
        hb.getChildren().addAll(label, combo);
        return hb;
    }

    @Data
    @AllArgsConstructor
    public static class Model {
        private String title;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
