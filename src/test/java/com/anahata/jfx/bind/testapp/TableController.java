package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.bind.BindModel;
import com.anahata.jfx.bind.BindView;
import com.anahata.jfx.bind.Binder;
import com.anahata.jfx.bind.table.BindTable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javax.annotation.PostConstruct;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import lombok.Getter;

/**
 * Tests of table binding.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Dependent
public class TableController {
    @Inject
    private Binder binder;
    
    @BindView
    @Getter
    private VBox vbox;
    
    @BindTable(property = People_mm.people.class, tableRow = PersonTableRow.class)
    private TableView<Person> personTable;
    
    private TableColumn<Person, String> firstName;
    
    private TableColumn<Person, String> lastName;
    
    @BindModel
    private final ObjectProperty<People> people = new SimpleObjectProperty<>(new People());
    
    @PostConstruct
    public void postConstruct() {
        vbox = new VBox(8);
        personTable = new TableView<>();
        firstName = column("firstName", "First Name");
        lastName = column("lastName", "Last Name");
        column("secondFirstName", "2nd First Name");
        column("secondLastName", "2nd Last Name");
        vbox.getChildren().add(personTable);
        
        people.get().getPeople().add(new Person("Joe", "Bloggs", "08 9111 2222"));
        people.get().getPeople().add(new Person("Jane", "Doe", "08 9333 4444"));
        
        binder.init(this);
        binder.bindFromModel();
    }
    
    private TableColumn<Person, String> column(String id, String heading) {
        TableColumn<Person, String> column = new TableColumn<>(heading);
        column.setId(id);
        personTable.getColumns().add(column);
        return column;
    }
}
