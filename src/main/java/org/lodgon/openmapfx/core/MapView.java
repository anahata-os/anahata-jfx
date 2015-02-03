/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.lodgon.openmapfx.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javafx.scene.layout.BorderPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Callback;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.lodgon.openmapfx.desktop.SimpleProviderPicker;
import org.lodgon.openmapfx.layer.LicenceLayer;
import org.lodgon.openmapfx.layer.RectangleLayer;
import org.lodgon.openmapfx.providers.WmsTileProvider;

/**
 * Custom map view control.
 */
@Slf4j
public class MapView extends BorderPane {

    @Getter
    private LayeredMap map;

    @Getter
    private SimpleProviderPicker providerPicker;

    @Getter
    private LicenceLayer licenceLayer;

    @Getter
    @Setter
    private Callback<String, Void> onOverlaySelect;

    @Getter
    @Setter
    private Callback<String, Void> onOverlayDeselect;

    /**
     * Instantiates a new {@code MapView}.
     */
    public MapView() {
        try {
            initialize();
        } catch (Exception ex) {
            log.error("Exception in initializing MapView ", ex);
        }
    }

    /**
     * Initializes the map on the map view.
     *
     * @throws Exception
     */
    protected void initialize() throws Exception {
        DefaultBaseMapProvider provider = new DefaultBaseMapProvider();
        provider.getTileProviders().add(new WmsTileProvider("https://mapsengine.google.com/09372590152434720789-00913315481290556980-4/wms/?REQUEST=GetCapabilities&amp;VERSION=1.3.0", "Landgate Imagery"));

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
        setPerthAsCenter();
        //showMyLocation();

        licenceLayer = new LicenceLayer(provider);
        map.getLayers().add(licenceLayer);
    }

    /**
     * Sets Perth to the center of the map.
     */
    public void setPerthAsCenter() {
        map.setCenter(-32.0622557454633, 115.651883586101);
    }

    /**
     * Adds an overlay rectangle with the provided number on it at the provided coordinates.
     *
     * @param number String to display on the overlay.
     * @param nw     NorthWest coordinates.
     * @param se     SouthEast coordinates.
     */
    public void addOverlay(String number, double[] nw, double[] se) {
        RectangleLayer positionLayer = new RectangleLayer(number);
        positionLayer.setId("overlay-" + number);
        positionLayer.setOnOverlaySelect(onOverlaySelect);
        positionLayer.setOnOverlayDeselect(onOverlayDeselect);
        map.getLayers().add(positionLayer);
        positionLayer.updatePosition(nw[0], nw[1], se[0], se[1]);
    }

    /**
     * Removes all the overlays on the map.
     */
    public void removeAllOverlays() {
        final List<MapLayer> overlays = new ArrayList<>();
        for (MapLayer layer : map.getLayers()) {
            if (layer instanceof RectangleLayer) {
                overlays.add(layer);
            }
        }
        map.getLayers().removeAll(overlays);
    }

    /**
     * Removes the overlay which has the provided number as the display value.
     *
     * @param number Display string of the overlay.
     */
    public void removeOverlay(String number) {
        String id = "overlay-" + number;
        for (Iterator<MapLayer> iterator = map.getLayers().iterator(); iterator.hasNext();) {
            MapLayer next = iterator.next();
            if (next instanceof RectangleLayer && id.equals(((RectangleLayer)next).getId())) {
                iterator.remove();
                break;
            }
        }
    }
    
    /**
     * Adds an overlay rectangle with the provided number on it at the provided coordinates.
     *
     * @param number String to display on the overlay.
     * @param nw     NorthWest coordinates.
     * @param se     SouthEast coordinates.
     */
    public void selectOverlay(String number) {
        String id = "overlay-" + number;
        for (Iterator<MapLayer> iterator = map.getLayers().iterator(); iterator.hasNext();) {
            MapLayer next = iterator.next();
            if (next instanceof RectangleLayer && id.equals(((RectangleLayer)next).getId())) {
                ((RectangleLayer)next).getSelected().set(true);
                break;
            }
        }
    }

    /**
     * Removes all the overlays on the map.
     */
    public void deselectAllOverlays() {
         for (MapLayer layer : map.getLayers()) {
            if (layer instanceof RectangleLayer) {
                ((RectangleLayer)layer).getSelected().set(false);
            }
        }
    }

    /**
     * Removes the overlay which has the provided number as the display value.
     *
     * @param number Display string of the overlay.
     */
    public void deselectOverlay(String number) {
        String id = "overlay-" + number;
        for (Iterator<MapLayer> iterator = map.getLayers().iterator(); iterator.hasNext();) {
            MapLayer next = iterator.next();
            if (next instanceof RectangleLayer && id.equals(((RectangleLayer)next).getId())) {
               ((RectangleLayer)next).getSelected().set(false);
                break;
            }
        }
    }
}
