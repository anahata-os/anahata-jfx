package com.anahata.jfx.bind;

import com.anahata.jfx.bind.table.BindTable;
import com.anahata.jfx.bind.table.BindingTableRow;
import com.anahata.jfx.message.GrowlParent;
import com.anahata.util.cdi.Cdi;
import com.anahata.util.config.internal.ApplicationPropertiesFactory;
import com.anahata.util.metamodel.MetaModel;
import com.anahata.util.metamodel.MetaModelProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javax.annotation.PostConstruct;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.junit.Test;

/**
 * Test validation group processing.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class ValidationGroupTest {
    @Test
    public void testValidation() {
        Controller controller = Cdi.get(Controller.class);
    }

    public static class Controller {
        @Inject
        private Binder binder;
        
        @Bind(property = Person_mm.name.class)
        private TextField name = new TextField();
        
        @BindTable(property = Person_mm.addresses.class, tableRow = AddressRow.class)
        private TableView<Address> addresses;
        
        @BindModel
        private ObjectProperty<Person> person = new SimpleObjectProperty<>();
        
        @PostConstruct
        public void postConstruct() {
            // UI.
            
            addresses = new TableView<>();
            TableColumn<Address, String> tc = new TableColumn<>();
            tc.setId("address");
            addresses.getColumns().add(tc);
            
            // Model.
            
            Person p = new Person();
            p.setName("Unit Test");
            Address a = new Address();
            a.setAddress("6 Somewhere Pl");
            p.getAddresses().add(a);
            
            // Bind.
            
            binder.init(this);
            person.set(p);
        }
    }
    
    public static class AddressRow extends BindingTableRow<Address> {
        @Bind(property = Address_mm.address.class)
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

        private List<Address> addresses = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class Address {
        @NotNull
        @Size(min = 3)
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
}
