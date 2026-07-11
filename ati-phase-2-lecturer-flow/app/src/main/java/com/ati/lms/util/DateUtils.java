package com.ati.lms.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Small date formatting helpers used across the UI. */
public final class DateUtils {
    private DateUtils() {}

    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public static String format(long millis) {
        if (millis <= 0) return "-";
        return FMT.format(new Date(millis));
    }
}
