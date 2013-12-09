package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.bind.Bind;
import com.anahata.jfx.bind.BindModel;
import com.anahata.jfx.bind.table.BindTableColumn;
import com.anahata.jfx.bind.table.BindingTableRow;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;

/**
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class PersonTableRow extends BindingTableRow<Person> {
    @BindTableColumn(id = "firstName")
    @Bind(property = Person_mm.firstName.class)
    private final Label firstName = new Label();
    
    @BindTableColumn(id = "lastName")
    @Bind(property = Person_mm.lastName.class)
    private final StringProperty lastName = new SimpleStringProperty();
    
    @BindTableColumn(id = "secondFirstName")
    @Bind(id = "secondPerson", property = Person_mm.firstName.class)
    private final Label secondFirstName = new Label();
    
    @BindTableColumn(id = "secondLastName")
    @Bind(id = "secondPerson", property = Person_mm.lastName.class)
    private final StringProperty secondLastName = new SimpleStringProperty();
    
    @BindModel(id = "secondPerson")
    private final ObjectProperty<Person> secondPerson = new SimpleObjectProperty<>(new Person("Second", "Person", "08 9555 6666"));
}
