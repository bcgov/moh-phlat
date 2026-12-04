package com.moh.phlat.backend.esb.util;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlrDataLoadUtils {

    public static final String EMPTY_STRING = "";
    private static final Logger logger = LoggerFactory.getLogger(PlrDataLoadUtils.class);


    /**
     * Formats the input string by replacing with empty String and trims
     *
     * @param value the string to format
     * @return the formatted string, or empty String if the input is null.
     */
    public static String formatString(String value) {
        if (value == null) {
            return EMPTY_STRING;
        }
        return value.trim();
    }

}
