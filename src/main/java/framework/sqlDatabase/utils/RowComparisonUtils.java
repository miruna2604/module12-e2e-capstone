package framework.sqlDatabase.utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Helpers that compare rows read from the JSON database with rows read from SQLite.
 */
public final class RowComparisonUtils {

    private static final int MAX_REPORTED_PROBLEMS = 10;

    private RowComparisonUtils() {
    }

    /** Canonical text of a value so JSON (Boolean, BigDecimal) and SQLite (Integer, Long) values compare equal. */
    public static String canonical(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? "1" : "0";
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
        }
        return value.toString();
    }

    /** Describes every difference between a JSON row and its SQLite row (empty when identical). */
    public static List<String> differences(Map<String, Object> jsonRow, Map<String, Object> sqlRow) {
        List<String> differences = new ArrayList<>();
        Set<String> fields = new LinkedHashSet<>(jsonRow.keySet());
        fields.addAll(sqlRow.keySet());
        for (String field : fields) {
            if (!sqlRow.containsKey(field)) {
                differences.add(field + ": exists only in JSON (" + jsonRow.get(field) + ")");
                continue;
            }
            String expected = canonical(jsonRow.get(field));
            String actual = canonical(sqlRow.get(field));
            if (expected == null ? actual != null : !expected.equals(actual)) {
                differences.add(field + ": JSON=" + expected + " SQLite=" + actual);
            }
        }
        return differences;
    }

    /**
     * Compares two lists of rows by id and describes every difference (empty when identical).
     *
     * @param expectedCount number of JSON rows that is expected, or a negative value to skip that check
     */
    public static List<String> compareRows(List<Map<String, Object>> jsonRows, List<Map<String, Object>> sqlRows, int expectedCount) {
        List<String> problems = new ArrayList<>();
        if (expectedCount >= 0 && jsonRows.size() != expectedCount) {
            problems.add("JSON has " + jsonRows.size() + " rows, expected " + expectedCount);
        }
        if (jsonRows.size() != sqlRows.size()) {
            problems.add("JSON has " + jsonRows.size() + " rows but SQLite has " + sqlRows.size());
        }
        Map<String, Map<String, Object>> sqlById = sqlRows.stream()
                .collect(Collectors.toMap(row -> String.valueOf(row.get("id")), row -> row, (a, b) -> a));
        for (Map<String, Object> jsonRow : jsonRows) {
            String id = String.valueOf(jsonRow.get("id"));
            Map<String, Object> sqlRow = sqlById.get(id);
            if (sqlRow == null) {
                problems.add("row " + id + " is missing in SQLite");
            } else {
                differences(jsonRow, sqlRow).forEach(difference -> problems.add("row " + id + " " + difference));
            }
            if (problems.size() > MAX_REPORTED_PROBLEMS) {
                problems.add("...");
                break;
            }
        }
        return problems;
    }
}
