package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.bind.BindModel;
import com.anahata.jfx.bind.BindView;
import com.anahata.jfx.bind.Binder;
import com.anahata.jfx.bind.table.BindTable;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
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
    
    @BindTable(id="something", property = Person_mm.pets.class, tableRow = PetTableRow.class)
    private TableView<Pet> petTable;
    
    private TableColumn<Person, String> firstName;
    
    private TableColumn<Person, String> lastName;
    
    private TableColumn<Pet, String> name;
    
    @BindModel
    private final ObjectProperty<People> people = new SimpleObjectProperty<>(new People());
    
    @BindModel(id = "something", autoBind = false)
    private final ObjectProperty<Person> person = new SimpleObjectProperty<>();
    
    @PostConstruct
    public void postConstruct() {
        vbox = new VBox(8);
        personTable = new TableView<>();
        firstName = column("firstName", "First Name", personTable);
        lastName = column("lastName", "Last Name", personTable);
        column("secondFirstName", "2nd First Name", personTable);
        column("secondLastName", "2nd Last Name", personTable);
        vbox.getChildren().add(personTable);
        
        
        petTable = new TableView<>();
        name = column ("name", "Name", petTable);
        vbox.getChildren().add(petTable);
        Button validate = new Button("validate");
        validate.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                binder.validate(true);
            }
        });
        vbox.getChildren().add(validate);
        
        List<Pet> pets1 = new ArrayList();
        pets1.add(new Pet("pet1"));
        pets1.add(new Pet("pet2"));
        List<Pet> pets2 = new ArrayList();
        pets2.add(new Pet("pet3"));
        people.get().getPeople().add(new Person("Joe", "Bloggs", "08 9111 2222", 45, pets1));
        people.get().getPeople().add(new Person("Jane", "Doe", "08 9333 4444", 55, pets2));
        
        binder.init(this);
        person.bind(personTable.getSelectionModel().selectedItemProperty());
        person.addListener(new ChangeListener<Person>() {
            @Override
            public void changed(
                    ObservableValue<? extends Person> observable, Person oldValue, Person newValue) {
                binder.bindFromModel(petTable);
            }
        });
        
        binder.bindFromModel();
    }
    
    private TableColumn column(String id, String heading, TableView tv) {
        TableColumn column = new TableColumn<>(heading);
        column.setId(id);
        column.setMinWidth(150);
        tv.getColumns().add(column);
        return column;
    }
}
