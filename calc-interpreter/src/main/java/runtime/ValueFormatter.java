package runtime;

import java.math.BigDecimal;

public final class ValueFormatter {
    private ValueFormatter() {}

    public static String format(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Double) {
            double d = (Double) value;
            // If it's effectively an integer, print without trailing ".0".
            double rounded = Math.rint(d);
            if (Math.abs(d - rounded) < 1e-9) {
                return String.valueOf((long) rounded);
            }
            // Otherwise strip trailing zeros (e.g., 1.2300 -> 1.23).
            BigDecimal bd = new BigDecimal(Double.toString(d));
            return bd.stripTrailingZeros().toPlainString();
        }
        if (value instanceof Integer) {
            return value.toString();
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? "true" : "false";
        }
        return value.toString();
    }
}

