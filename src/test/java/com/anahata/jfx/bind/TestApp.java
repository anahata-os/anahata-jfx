package com.anahata.jfx.bind;

import com.anahata.jfx.test.TestProperties;
import com.anahata.jfx.JfxUtils;
import com.anahata.util.cdi.Cdi;
import com.anahata.util.metamodel.MetaModel;
import com.anahata.util.metamodel.MetaModelProperty;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
        
        stage.setWidth(1000);
        stage.setHeight(800);
        
        TabPane tabPane = new TabPane();
        tab(tabPane, "Disabled Processing", createDisabledTab());
        tab(tabPane, "Validation", createValidationTab());
        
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
    
    private static Tab tab(TabPane tabPane, String title, Node node) {
        Tab tab = new Tab(title);
        tab.setClosable(false);
        tab.setContent(node);
        tabPane.getTabs().add(tab);
        return tab;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    //== classes ======================================================================================================
    
    @Getter
    public static class PersonController {
        @Inject
        private Binder binder;
        
        @BindView
        private VBox vbox;
        
        private TabPane tabPane;
        
        //== first tab ==============================================
        
        private Tab firstTab;
        
        @BindSubView
        private VBox firstVbox;
        
        private GridPane firstGridPane;
        
        private Label firstNameLabel;
        
        @Bind(property = Person_mm.firstName.class)
        private TextField firstName;
        
        private Label lastNameLabel;
        
        @Bind(property = Person_mm.lastName.class)
        private TextField lastName;
        
        //== second tab =============================================
        
        private Tab secondTab;
        
        @BindSubView
        private VBox secondVbox;
        
        private GridPane secondGridPane;
        
        private Label phoneNumberLabel;
        
        @Bind(property = Person_mm.phoneNumber.class)
        private TextField phoneNumber;
        
        //== other ==================================================
        
        private Button validate;
        
        @BindModel
        private ObjectProperty<Person> model = new SimpleObjectProperty<>(new Person());
        
        @PostConstruct
        public void postConstruct() {
            tabPane = new TabPane();
            
            firstVbox = new VBox(8);
            firstVbox.setPadding(new Insets(8, 8, 8, 100));

            firstGridPane = new GridPane();
            firstGridPane.setHgap(8);
            firstGridPane.setVgap(8);
            firstGridPane.setPadding(new Insets(0, 0, 0, 50));
            ColumnConstraints col1 = new ColumnConstraints(100);
            ColumnConstraints col2 = new ColumnConstraints(100, 100, Double.MAX_VALUE);
            firstGridPane.getColumnConstraints().addAll(col1, col2);

            firstNameLabel = new Label("First Name");
            firstGridPane.add(firstNameLabel, 0, 0);

            firstName = new TextField();
            firstGridPane.add(firstName, 1, 0);

            lastNameLabel = new Label("Last Name");
            firstGridPane.add(lastNameLabel, 0, 1);

            lastName = new TextField();
            firstGridPane.add(lastName, 1, 1);

            firstVbox.getChildren().add(firstGridPane);
            
            firstTab = tab(tabPane, "Name", firstVbox);
            
            secondVbox = new VBox(8);
            secondVbox.setPadding(new Insets(8, 8, 8, 8));
            
            secondGridPane = new GridPane();
            secondGridPane.setHgap(8);
            secondGridPane.setVgap(8);
            secondGridPane.getColumnConstraints().addAll(col1, col2);
            
            phoneNumberLabel = new Label("Phone Number");
            secondGridPane.add(phoneNumberLabel, 0, 0);
            
            phoneNumber = new TextField();
            secondGridPane.add(phoneNumber, 1, 0);
            
            secondVbox.getChildren().add(secondGridPane);
            secondTab = tab(tabPane, "Phone", secondVbox);
            
            vbox = new VBox(8);
            
            validate = new Button("Validate");
            
            validate.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent t) {
                    binder.validate(true);
                }
            });
            
            vbox.getChildren().add(tabPane);
            vbox.getChildren().add(validate);
            
            binder.init(this);
        }
    }
    
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class Person {
        @NotNull
        @Size(min = 3)
        private String firstName;
        
        @NotNull
        @Size(min = 3)
        private String lastName;
        
        @NotNull
        private String phoneNumber;
    }
    
    public static class Person_mm extends MetaModel {
        public static final Person_mm INSTANCE = new Person_mm();
        
        public Person_mm() {
            super(Person.class);
        }
        
        public static class firstName extends MetaModelProperty {
            public static final Person_mm.firstName INSTANCE = new Person_mm.firstName();
            
            public firstName() {
                super(Person.class, String.class, "firstName");
            }
        }
        
        public static class lastName extends MetaModelProperty {
            public static final Person_mm.lastName INSTANCE = new Person_mm.lastName();
            
            public lastName() {
                super(Person.class, String.class, "lastName");
            }
        }
        
        public static class phoneNumber extends MetaModelProperty {
            public static final Person_mm.phoneNumber INSTANCE = new Person_mm.phoneNumber();
            
            public phoneNumber() {
                super(Person.class, String.class, "phoneNumber");
            }
        }
    }
}
