package com.meridian.util;

import java.util.Collection;

/** Builds the small JSON arrays that the JSP pages pass to Chart.js. */
public final class JsonUtil {

    private JsonUtil() { }

    /**
     * Converts a collection to a JSON array. Numbers are written as they are,
     * everything else becomes an escaped string.
     * @param items labels or values for a chart
     * @return a JSON array such as ["Mon","Tue"] or [1.5,2]
     */
    public static String toJsonArray(Collection<?> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object item : items) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            if (item instanceof Number) {
                sb.append(item);
            } else {
                // Escape backslashes and quotes so the label cannot break the JSON
                String text = String.valueOf(item).replace("\\", "\\\\").replace("\"", "\\\"");
                sb.append('"').append(text).append('"');
            }
        }
        return sb.append(']').toString();
    }
}
