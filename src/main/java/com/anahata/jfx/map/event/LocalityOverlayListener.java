package com.anahata.jfx.map.event;

/**
 * Interface to capture click events on locality overlay.
 *
 * @author Sai Pradeep Dandem <sai@anahata-it.com.au>
 */
public interface LocalityOverlayListener {
    /**
     * Notifies a locality has been clicked
     *
     * @param id the marker id.
     */
    public void localityClicked(Object id);
}
