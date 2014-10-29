/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.bind.converter.string;

import com.anahata.jfx.bind.converter.Converter;
import java.math.BigDecimal;

/**
 *
 * @author Narayan G. Maharjan &lt;me@ngopal.com.np&gt;
 */
public class DollarValueConverter implements Converter<BigDecimal, String> {

    @Override
    public BigDecimal getAsDomainModelValue(Object node, String nodeModelValue) {
        try {
            return new BigDecimal(nodeModelValue.replace("$", ""));
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public String getAsNodeModelValue(Object node, BigDecimal domainModelValue) {
        if (domainModelValue == null) {
            return null;
        }
        return "$" + domainModelValue;
    }

    @Override
    public String format(String value) {
        return value;
    }

}
