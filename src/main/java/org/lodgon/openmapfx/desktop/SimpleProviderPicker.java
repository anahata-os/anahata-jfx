/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.lodgon.openmapfx.desktop;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import org.lodgon.openmapfx.core.*;

/**
 *
 * @author Geoff Capper
 */
public class SimpleProviderPicker extends HBox {
    
    private final ComboBox<TileProvider> cmbProviders;
    private final ComboBox<MapTileType> tileType;
    
    public SimpleProviderPicker(DefaultBaseMapProvider provider) {
        super(4);
        this.setStyle("-fx-padding:4px");
        
        if (provider.getTileProviders().isEmpty()) {
            throw new IllegalArgumentException("Providers array passed to SimpleProviderPicker cannot be null or empty.");
        }
        
        cmbProviders = new ComboBox<>(FXCollections.observableArrayList(provider.getTileProviders()));
        cmbProviders.valueProperty().addListener((ObservableValue<? extends TileProvider> obs, TileProvider o, TileProvider n) -> {
            setCurrentTileProvider(n);
        });
        tileType = new ComboBox<>();
        getChildren().addAll(cmbProviders, tileType);
        
        cmbProviders.getSelectionModel().select(provider.getTileProviders().get(0));
        provider.tileProviderProperty().bind(cmbProviders.getSelectionModel().selectedItemProperty());
        provider.tileTypeProperty().bind(tileType.getSelectionModel().selectedItemProperty());
		
    }
    
    private void setCurrentTileProvider(TileProvider tp) {
        tileType.getItems().setAll(tp.getTileTypes());
        tileType.getSelectionModel().select(tp.getTileTypes().get(0));
    }
    
    public ReadOnlyObjectProperty<MapTileType> selectedTileTypeProperty() {
        return tileType.getSelectionModel().selectedItemProperty();
    }
    
}
