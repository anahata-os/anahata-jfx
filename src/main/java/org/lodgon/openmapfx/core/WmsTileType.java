/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.lodgon.openmapfx.core;

import org.geotools.data.ows.Layer;
import org.geotools.data.wms.WebMapServer;
import org.geotools.data.wms.request.GetMapRequest;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.CRS;

/**
 *
 * @author pablo
 */
public class WmsTileType implements MapTileType {

    private final WebMapServer wms;

    private final Layer layer;

    private final String attributionNotice;

    public WmsTileType(WebMapServer wms, Layer layer) {
        this.wms = wms;
        this.layer = layer;
        this.attributionNotice = "";
    }

    /** The display name for this type of tile, for use in the user interface.
     *
     * @return
     */
    @Override
    public String getTypeName() {
        return layer.toString();
    }

    /** Returns the base URL for obtaining this type of tile from the tile provider.
     *
     * @return The base URL, ending in a forward slash so that zoom and location
     *         can be appended directly.
     */
    @Override
    public String getBaseURL(int zoom, long i, long j) {
        System.out.println("getBaseUrl " + zoom + "/" + i + "/" + j);
        double north = tile2lat(j, zoom);
        double south = tile2lat(j + 1, zoom);
        double west = tile2lon(i, zoom);
        double east = tile2lon(i + 1, zoom);

        double[] nw = {north, west};
        double[] se = {south, east};

        GetMapRequest mapRequest = wms.createGetMapRequest();
        mapRequest.addLayer(layer);
        mapRequest.setDimensions("256", "256");
        mapRequest.setFormat("image/png");
        System.out.println("Map request " + mapRequest);

        //ReferencedEnvelope envelope = new ReferencedEnvelope(nw[0], nw[1], se[0], se[1], CRS.decode("EPSG:4326"));
        try {
            ReferencedEnvelope envelope = new ReferencedEnvelope(nw[0], se[0], nw[1], se[1], CRS.decode("EPSG:4326"));
            String srs = layer.getSrs().iterator().next();
            envelope = envelope.transform(CRS.decode(srs), true);
            System.out.println("Transformed envelope = " + envelope);
            mapRequest.setSRS(srs);
            mapRequest.setBBox(envelope);
            System.out.println(mapRequest.getFinalURL());
            return mapRequest.getFinalURL().toString();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
        //return baseURL + zoom + "/" + i + "/" + j + ".png";
    }

    @Override
    public String getAttributionNotice() {
        return "";
    }

    @Override
    public String toString() {
        return getTypeName();
    }

    static double tile2lon(long x, int z) {
        return x / Math.pow(2.0, z) * 360.0 - 180;
    }

    static double tile2lat(long y, int z) {
        double n = Math.PI - (2.0 * Math.PI * y) / Math.pow(2.0, z);
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

}
