/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.lodgon.openmapfx.providers;

import java.net.URL;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.geotools.data.ows.Layer;
import org.geotools.data.ows.WMSCapabilities;
import org.geotools.data.wms.WebMapServer;
import org.lodgon.openmapfx.core.TileProvider;
import org.lodgon.openmapfx.core.WmsTileType;


/**
 * 
 * @author pablo
 */
public class WmsTileProvider implements TileProvider {
    
    private List<WmsTileType> tileTypes = new LinkedList<>();
    
    public WmsTileProvider(String capabilitiesURL, String defaultLayer) throws Exception {
        WebMapServer wms = new WebMapServer(new URL(capabilitiesURL));
        WMSCapabilities caps = wms.getCapabilities();
        for (Iterator i = caps.getLayerList().iterator(); i.hasNext();) {
            Layer layer = (Layer)i.next();          
            WmsTileType tileType = new WmsTileType(wms, layer);            
            if (layer.getTitle().equalsIgnoreCase(defaultLayer)) {
                tileTypes.add(0, tileType);
            }  else {
                tileTypes.add(tileType);
            }
        }
    }
    
    @Override
    public String getProviderName() {
        return "Landgate";
    }

    @Override
    public List<WmsTileType> getTileTypes() {
        return tileTypes;
    }
    
    @Override
    public WmsTileType getDefaultType() {
        return tileTypes.get(0);
    }

    @Override
    public String getAttributionNotice() {
        return "© Landgate";
    }
    
    @Override
    public String toString() {
        return getProviderName();
    }
    
}
