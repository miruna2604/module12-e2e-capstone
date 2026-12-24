package framework.sqlDatabase.support;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.sqlDatabase.SqlDbConnection;
import framework.sqlDatabase.SqlQueryExecutor;
import framework.sqlDatabase.SqliteDbConnection;

import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static framework.sqlDatabase.utils.RowComparisonUtils.canonical;
import static framework.sqlDatabase.utils.RowComparisonUtils.compareRows;
import static framework.sqlDatabase.utils.RowComparisonUtils.differences;

/**
 * Reads the JSON database (RWA/data/database.json) and its SQLite mirror (RWA/backend/sqlite/sqldatabase.db)
 * side by side. The SQLite copy is written asynchronously by the RWA backend, so the await* methods poll
 * until both databases agree or the timeout expires.
 */
public class DualDatabase implements AutoCloseable {

    /** Collections of the JSON database, which are also the table names in SQLite. */
    public static final List<String> TABLES = List.of(
            "users", "bankaccounts", "contacts", "transactions",
            "likes", "comments", "notifications", "banktransfers");

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final long POLL_MILLIS = 100;

    private final IDbConnection json = DatabaseConnectionUtils.createConnection();
    private final SqlDbConnection sqlConnection = new SqliteDbConnection();
    private final SqlQueryExecutor sql = new SqlQueryExecutor(sqlConnection);

    public DualDatabase() {
        try {
            sqlConnection.connect();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not connect to the SQLite database", e);
        }
    }

    @Override
    public void close() {
        try {
            sqlConnection.close();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not close the SQLite connection", e);
        }
    }

    public SqlDbConnection sqlConnection() {
        return sqlConnection;
    }

    public SqlQueryExecutor sql() {
        return sql;
    }

    public IDbConnection json() {
        return json;
    }

    // ---------------------------------------------------------------- reading

    public List<Map<String, Object>> jsonRows(String table) {
        return json.getAllRows(table);
    }

    public List<Map<String, Object>> sqlRows(String table) {
        return query(() -> sql.executeQuery("SELECT * FROM " + table + " ORDER BY id"));
    }

    public Optional<Map<String, Object>> jsonRow(String table, String id) {
        return jsonRows(table).stream().filter(row -> id.equals(row.get("id"))).findFirst();
    }

    public Optional<Map<String, Object>> sqlRow(String table, String id) {
        Map<String, Object> row = query(() -> sql.getRowById(table, id));
        return row.isEmpty() ? Optional.empty() : Optional.of(row);
    }

    public List<Map<String, Object>> jsonRowsWhere(String table, String column, String value) {
        return jsonRows(table).stream()
                .filter(row -> value.equals(row.get(column)))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> sqlRowsWhere(String table, String column, String value) {
        return query(() -> sql.getRowsByColumn(table, column, value));
    }

    public long sqlCount(String table) {
        return query(() -> sql.getTableRowCount(table));
    }

    public long jsonCount(String table) {
        return jsonRows(table).size();
    }

    // ---------------------------------------------------------------- asserting

    /** The row in JSON followed by the row in SQLite; fails when either one is missing. */
    public List<Map<String, Object>> rowsInBoth(String table, String id) {
        return List.of(
                jsonRow(table, id).orElseThrow(() -> new AssertionError(table + " " + id + " is missing in JSON")),
                sqlRow(table, id).orElseThrow(() -> new AssertionError(table + " " + id + " is missing in SQLite")));
    }

    /** Fails unless every expected field (canonical text) has that value in both the JSON and the SQLite row. */
    public void assertFieldsInBoth(String table, String id, Map<String, String> expectedFields) {
        List<Map<String, Object>> rows = rowsInBoth(table, id);
        String[] databases = {"JSON", "SQLite"};
        for (int i = 0; i < rows.size(); i++) {
            for (Map.Entry<String, String> expected : expectedFields.entrySet()) {
                String actual = canonical(rows.get(i).get(expected.getKey()));
                if (!expected.getValue().equals(actual)) {
                    throw new AssertionError(String.format("%s %s.%s of %s: expected <%s> but was <%s>",
                            databases[i], table, expected.getKey(), id, expected.getValue(), actual));
                }
            }
        }
    }

    // ---------------------------------------------------------------- waiting for the sync

    /** Waits until the row exists in both databases with identical values and returns the JSON row. */
    public Map<String, Object> awaitRowInBoth(String table, String id) {
        return awaitRowInBoth(table, id, null);
    }

    /** Same as {@link #awaitRowInBoth(String, String)} and also waits until the JSON row satisfies the condition. */
    public Map<String, Object> awaitRowInBoth(String table, String id, Predicate<Map<String, Object>> jsonCondition) {
        await(table + " row " + id + " must be identical in JSON and SQLite", () -> {
            Optional<Map<String, Object>> jsonRow = jsonRow(table, id);
            Optional<Map<String, Object>> sqlRow = sqlRow(table, id);
            if (jsonRow.isEmpty()) {
                return List.of("row is missing in the JSON database");
            }
            if (jsonCondition != null && !jsonCondition.test(jsonRow.get())) {
                return List.of("JSON row does not satisfy the expected condition yet: " + jsonRow.get());
            }
            if (sqlRow.isEmpty()) {
                return List.of("row is missing in the SQLite database");
            }
            return differences(jsonRow.get(), sqlRow.get());
        });
        return jsonRow(table, id).orElseThrow();
    }

    public void awaitRowAbsentInBoth(String table, String id) {
        await(table + " row " + id + " must be absent from JSON and SQLite", () -> {
            List<String> problems = new ArrayList<>();
            if (jsonRow(table, id).isPresent()) {
                problems.add("row still exists in the JSON database");
            }
            if (sqlRow(table, id).isPresent()) {
                problems.add("row still exists in the SQLite database");
            }
            return problems;
        });
    }

    /** Waits until the rows of a table matching column=value are identical in JSON and SQLite; returns the JSON rows. */
    public List<Map<String, Object>> awaitRowsInBoth(String table, String column, String value, int expectedCount) {
        await(expectedCount + " " + table + " rows with " + column + "=" + value + " must be identical in JSON and SQLite",
                () -> compareRows(jsonRowsWhere(table, column, value), sqlRowsWhere(table, column, value), expectedCount));
        return jsonRowsWhere(table, column, value);
    }

    public void awaitTableInSync(String table) {
        await("table " + table + " must be identical in JSON and SQLite",
                () -> compareRows(jsonRows(table), sqlRows(table), -1));
    }

    /** Polls the problems supplier until it returns an empty list, failing with the last problems on timeout. */
    public void await(String description, Supplier<List<String>> problemsSupplier) {
        long deadline = System.nanoTime() + TIMEOUT.toNanos();
        List<String> problems;
        do {
            problems = problemsSupplier.get();
            if (problems.isEmpty()) {
                return;
            }
            sleep();
        } while (System.nanoTime() < deadline);
        throw new AssertionError("Timed out after " + TIMEOUT.toSeconds() + "s: " + description
                + System.lineSeparator() + String.join(System.lineSeparator(), problems));
    }

    private static void sleep() {
        try {
            Thread.sleep(POLL_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the database sync", e);
        }
    }

    private static <T> T query(SqlCall<T> call) {
        try {
            return call.run();
        } catch (SQLException e) {
            throw new IllegalStateException("SQLite query failed", e);
        }
    }

    @FunctionalInterface
    private interface SqlCall<T> {
        T run() throws SQLException;
    }
}
