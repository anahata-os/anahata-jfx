package com.anahata.jfx.bind;

import com.anahata.jfx.bind.table.BindTable;
import com.anahata.jfx.bind.table.BindTableColumn;
import com.anahata.jfx.bind.table.BindingTableRow;
import com.anahata.jfx.bind.table.BindingTableView;
import com.anahata.jfx.message.GrowlParent;
import com.anahata.test.runner.JavaFxCdiRunner;
import com.anahata.util.config.internal.ApplicationPropertiesFactory;
import com.anahata.util.metamodel.MetaModel;
import com.anahata.util.metamodel.MetaModelProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javax.annotation.PostConstruct;
import javax.enterprise.inject.Instance;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/**
 * Test validation group processing.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@RunWith(JavaFxCdiRunner.class)
public class ValidationGroupTest {
    @Inject
    private Instance<Controller> controllerFactory;
    
    @Test
    public void testValidation() {
        Controller controller = controllerFactory.get();
        assertTrue(controller.binder.formValidProperty().get());
        assertFalse(controller.binder.getFormValidProperty(TestValidationGroup.class).get());
        BindingTableView btv = (BindingTableView)controller.addresses.getUserData();
        
        for (BindingTableRow btr : btv.getTableRows()) {
            if (btr.isHasValue()) {
                AddressRow ar = (AddressRow)btr;
                ar.address.setText("Valid address");
            }
        }
        
        controller.refresh();
        assertTrue(controller.binder.getFormValidProperty(TestValidationGroup.class).get());
    }

    public static class Controller {
        @Inject
        private Binder binder;
        
        private Scene scene;
        
        @Bind(property = Person_mm.name.class)
        private TextField name = new TextField();
        
        @BindTable(property = Person_mm.addresses.class, tableRow = AddressRow.class)
        private TableView<Address> addresses;
        
        @BindModel
        private ObjectProperty<Person> person = new SimpleObjectProperty<>();
        
        private Person personModel;
        
        private Address addressModel;
        
        @PostConstruct
        public void postConstruct() {
            // UI.
            
            Stage stage = new Stage();
            Group root = new Group();
            scene = new Scene(root);
            stage.setScene(scene);
            root.getChildren().add(name);
            addresses = new TableView<>();
            TableColumn<Address, String> tc = new TableColumn<>();
            tc.setId("address");
            addresses.getColumns().add(tc);
            root.getChildren().add(addresses);
            
            // Model.
            
            personModel = new Person();
            personModel.setName("Unit Test");
            addressModel = new Address();
            addressModel.setAddress("Fail");
            personModel.getAddresses().add(addressModel);
            
            // Bind.
            
            binder.init(this);
            binder.addValidationGroup(TestValidationGroup.class);
            person.set(personModel);
            
            // Force a render without displaying any UI.
            
            refresh();
        }
        
        public void refresh() {
            scene.snapshot(null);
        }
    }
    
    public static class AddressRow extends BindingTableRow<Address> {
        @Bind(property = Address_mm.address.class)
        @BindTableColumn(id = "address")
        private TextField address = new TextField();
        
        @BindModel(autoBind = false)
        private ObjectProperty<Address> model = new SimpleObjectProperty<>();
        
        @Override
        public ObjectProperty<Address> modelProperty() {
            return model;
        }
    }
    
    @Getter
    @Setter
    public static class Person {
        @NotNull
        private String name;
        
        @Valid
        private List<Address> addresses = new ArrayList<>();
    }
    
    @ToString
    @Getter
    @Setter
    public static class Address {
        @NotNull
        @Size(min = 5, groups = TestValidationGroup.class)
        private String address;
    }
    
    public static class Person_mm extends MetaModel {
        public static final Person_mm INSTANCE = new Person_mm();
        
        public Person_mm() {
            super(Person_mm.class);
        }
        
        public static class name extends MetaModelProperty {
            public static final Person_mm.name INSTANCE = new Person_mm.name();
            
            public name() {
                super(Person.class, String.class, "name");
            }
        }
        
        public static class addresses extends MetaModelProperty {
            public static final Person_mm.addresses INSTANCE = new Person_mm.addresses();
            
            public addresses() {
                super(Person.class, List.class, "addresses");
            }
        }
    }
    
    public static class Address_mm extends MetaModel {
        public static final Address_mm INSTANCE = new Address_mm();
        
        public Address_mm() {
            super(Address_mm.class);
        }
        
        public static class address extends MetaModelProperty {
            public static final Address_mm.address INSTANCE = new Address_mm.address();
            
            public address() {
                super(Address.class, String.class, "address");
            }
        }
    }
    
    public static class TestGrowlProducer {
        @Produces
        @GrowlParent
        public Pane getGrowlParent() {
            return new Pane();
        }
    }

    public static class TestPropertiesFactory implements ApplicationPropertiesFactory {
        private Properties props = new Properties();

        @Override
        public Properties getAppProperties() {
            return props;
        }
    }

    public static class ValidatorProducer {
        @Produces
        public Validator getValidator() {
            ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
            return factory.getValidator();
        }
    }
    
    public interface TestValidationGroup {
    }
}
