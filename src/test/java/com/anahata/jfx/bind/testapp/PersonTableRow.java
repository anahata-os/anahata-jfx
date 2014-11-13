package com.anahata.jfx.bind.testapp;

import com.anahata.jfx.bind.Bind;
import com.anahata.jfx.bind.table.BindTableColumn;
import com.anahata.jfx.bind.table.BindingTableRow;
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
    
    
}
