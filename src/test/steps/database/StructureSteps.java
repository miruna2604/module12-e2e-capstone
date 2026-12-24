package steps.database;

import context.DatabaseContext;
import framework.sqlDatabase.support.DualDatabase;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the SQLite database exposes the same tables and fields as the JSON database. */
public class StructureSteps {

    private final DatabaseContext database;

    public StructureSteps(DatabaseContext database) {
        this.database = database;
    }

    @Given("the JSON and SQLite databases are available")
    public void databasesAreAvailable() {
        database.db();
    }

    @Then("the SQLite connection is established and answers a query")
    public void sqliteConnectionAnswersAQuery() throws SQLException {
        DualDatabase db = database.db();
        assertThat(db.sqlConnection().isConnected()).as("SQLite connection state").isTrue();
        assertThat(db.sqlConnection().getConnectionInfo()).contains("SQLite Connection Pool");
        try (Connection connection = db.sqlConnection().getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT 1")) {
            assertThat(result.next()).isTrue();
            assertThat(result.getInt(1)).isEqualTo(1);
        }
    }

    @Then("the JSON database exposes all the RWA collections")
    public void jsonExposesAllCollections() {
        assertThat(database.db().json().getTableNames()).containsExactlyInAnyOrderElementsOf(DualDatabase.TABLES);
    }

    @Then("the SQLite tables have the same names as the JSON collections")
    public void tablesHaveTheSameNames() throws SQLException {
        DualDatabase db = database.db();
        assertThat(db.sqlConnection().getTableNames()).containsExactlyInAnyOrderElementsOf(db.json().getTableNames());
    }

    @Then("a second SQLite connection reads the same row counts")
    public void secondConnectionReadsTheSameRowCounts() {
        DualDatabase db = database.db();
        try (DualDatabase other = new DualDatabase()) {
            for (String table : DualDatabase.TABLES) {
                assertThat(other.sqlCount(table)).as("%s count from a second connection", table)
                        .isEqualTo(db.sqlCount(table));
            }
        }
    }

    @Then("the columns of the SQLite table {string} are exactly the JSON fields")
    public void columnsMatchJsonFields(String table) throws SQLException {
        DualDatabase db = database.db();
        Set<String> jsonFields = db.jsonRows(table).stream()
                .flatMap(row -> row.keySet().stream())
                .collect(Collectors.toCollection(TreeSet::new));
        Set<String> sqliteColumns = new TreeSet<>(db.sqlConnection().getColumnNames(table));

        assertThat(sqliteColumns)
                .as("Columns of SQLite table %s compared with the fields used in the JSON collection", table)
                .isEqualTo(jsonFields);
    }

    @Then("JSON and SQLite hold the same number of rows in {string}")
    public void rowCountsMatch(String table) {
        DualDatabase db = database.db();
        db.await("row counts of " + table + " must match", () ->
                db.jsonCount(table) == db.sqlCount(table)
                        ? List.of()
                        : List.of("JSON=" + db.jsonCount(table) + " SQLite=" + db.sqlCount(table)));
        assertThat(db.sqlCount(table)).isEqualTo(db.jsonCount(table));
    }

    @Then("SQLite declares the reference columns {string} of {string} as foreign keys")
    public void foreignKeysAreDeclared(String columns, String table) throws SQLException {
        Set<String> declared = new LinkedHashSet<>();
        try (Connection connection = database.db().sqlConnection().getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA foreign_key_list(" + table + ")")) {
            while (result.next()) {
                declared.add(result.getString("from"));
            }
        }
        assertThat(declared).containsExactlyInAnyOrderElementsOf(Arrays.asList(columns.split(",\\s*")));
    }
}
