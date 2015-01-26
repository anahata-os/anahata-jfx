/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.lodgon.openmapfx.core;

import javafx.scene.layout.BorderPane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import org.lodgon.openmapfx.desktop.SimpleProviderPicker;
import org.lodgon.openmapfx.layer.LicenceLayer;

public class MapView extends BorderPane {

    @Getter
    private LayeredMap map;
    @Getter
    private SimpleProviderPicker providerPicker;
    @Getter
    private LicenceLayer licenceLayer;

    public void initialize() throws Exception {
        DefaultBaseMapProvider provider = new DefaultBaseMapProvider();
        //provider.getTileProviders().add(0, new WmsTileProvider("https://mapsengine.google.com/09372590152434720789-00913315481290556980-4/wms/?REQUEST=GetCapabilities&amp;VERSION=1.3.0", "Landgate Imagery"));

        providerPicker = new SimpleProviderPicker(provider);
        map = new LayeredMap(provider);
        BorderPane cbp = new BorderPane();
        cbp.setCenter(map);
        Rectangle clip = new Rectangle(700, 600);
        cbp.setClip(clip);
        clip.heightProperty().bind(cbp.heightProperty());
        clip.widthProperty().bind(cbp.widthProperty());
    
        setTop(providerPicker);
        setCenter(cbp);

        map.setZoom(8);
        map.setCenter(-32.0622557454633, 115.651883586101);
        //showMyLocation();
        
        licenceLayer = new LicenceLayer(provider);
        map.getLayers().add(licenceLayer);
        
    }
    
    
    
    
}
