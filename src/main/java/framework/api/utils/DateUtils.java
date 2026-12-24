package framework.api.utils;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

public class DateUtils {


    private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    public static String getTodaysDateInFormat(String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        LocalDateTime now = LocalDateTime.now();
        return now.format(formatter);
    }

    public static String getTodaysDateInFormat() {
        return getTodaysDateInFormat(DATE_FORMAT);
    }

    public static boolean isDateWithinToleranceFromNow(String date, int toleranceInSeconds) {
        if (toleranceInSeconds < 0) {
            throw new IllegalArgumentException("Tolerance must be greater than or equal to 0");
        }
        Instant parsedDate = Instant.parse(date);
        Duration difference = Duration.between(Instant.now(), parsedDate).abs();
        return difference.compareTo(Duration.ofSeconds(toleranceInSeconds)) <= 0;
    }
}
