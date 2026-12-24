package framework.api.utils;

public class ConversionUtils {

    public static String obtainUnitsAmountAsString(long unitsAmountInCents) {
        return String.valueOf(unitsAmountInCents/100);
    }
}
