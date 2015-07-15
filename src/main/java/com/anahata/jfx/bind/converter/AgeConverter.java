/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.bind.converter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 *
 * @author Arslan
 */
public class AgeConverter implements Converter<Date, String> {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");

    @Override
    public Date getAsDomainModelValue(Object node, String nodeModelValue) {
        if (nodeModelValue == null) {
            return null;
        }
        try {
            return DATE_FORMAT.parse(nodeModelValue);
        } catch (ParseException ex) {
            return null;
        }
    }

    @Override
    public String getAsNodeModelValue(Object node, Date domainModelValue) {
        if (domainModelValue == null) {
            return null;
        }

        Calendar c = Calendar.getInstance();
        long diff = c.getTime().getTime() - domainModelValue.getTime();
        double year = 1000 * 60 * 60 * 24 * 365;
        int ageYears = (int)Math.round(diff / year);

        if (ageYears == 0) {
            double months = 1000 * 60 * 60 * 24 * 30;
            int ageMonths = (int)Math.round(diff / months);

            if (ageMonths == 0) {
                double days = 1000 * 60 * 60 * 24;
                return (int)Math.round(diff / days) + " Days";
            }

            return ageMonths + "Months";
        }

        return ageYears + "";
    }

    @Override
    public String format(String value) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}
