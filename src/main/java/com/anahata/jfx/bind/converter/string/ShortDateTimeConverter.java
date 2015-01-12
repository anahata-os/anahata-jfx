/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.bind.converter.string;

/**
 *
 * @author Arslan
 */
public class ShortDateTimeConverter extends AbstractDateConverter  {

    @Override
    public String getPattern() {
        return "dd/MM/yyyy hh:mm";
    }

}
