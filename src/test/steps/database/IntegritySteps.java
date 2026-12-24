package steps.database;

import context.DatabaseContext;
import framework.sqlDatabase.support.DualDatabase;
import framework.sqlDatabase.utils.RowComparisonUtils;
import io.cucumber.java.en.Then;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks the data in both databases: content parity, unique keys and referential integrity. */
public class IntegritySteps {

    private final DatabaseContext database;

    public IntegritySteps(DatabaseContext database) {
        this.database = database;
    }

    @Then("every row of {string} has the same values in JSON and SQLite")
    public void tableContentIsIdentical(String table) {
        database.db().awaitTableInSync(table);
    }

    @Then("the ids of {string} are unique in JSON and SQLite")
    public void idsAreUnique(String table) {
        DualDatabase db = database.db();
        List<Object> jsonIds = db.jsonRows(table).stream().map(row -> row.get("id")).collect(Collectors.toList());
        List<Object> sqlIds = db.sqlRows(table).stream().map(row -> row.get("id")).collect(Collectors.toList());

        assertThat(jsonIds).as("ids in JSON collection %s", table).doesNotHaveDuplicates().doesNotContainNull();
        assertThat(sqlIds).as("ids in SQLite table %s", table).doesNotHaveDuplicates().doesNotContainNull();
    }

    @Then("{string} has no {string} value without a matching row in {string} in JSON or SQLite")
    public void noOrphanedReferences(String childTable, String column, String parentTable) throws SQLException {
        DualDatabase db = database.db();
        Set<Object> parentIds = db.jsonRows(parentTable).stream()
                .map(row -> row.get("id"))
                .collect(Collectors.toCollection(HashSet::new));
        long jsonOrphans = db.jsonRows(childTable).stream()
                .map(row -> row.get(column))
                .filter(value -> value != null && !value.toString().isEmpty())
                .filter(value -> !parentIds.contains(value))
                .count();
        long sqlOrphans = db.sql().countOrphans(childTable, column, parentTable, "id");

        assertThat(jsonOrphans).as("JSON: %s.%s without a matching %s", childTable, column, parentTable).isZero();
        assertThat(sqlOrphans).as("SQLite: %s.%s without a matching %s", childTable, column, parentTable).isZero();
    }

    @Then("every notification refers to exactly one kind in JSON and SQLite")
    public void notificationsHaveExactlyOneKind() {
        DualDatabase db = database.db();
        for (List<Map<String, Object>> rows : List.of(db.jsonRows("notifications"), db.sqlRows("notifications"))) {
            for (Map<String, Object> notification : rows) {
                long kinds = Stream.of("status", "likeId", "commentId")
                        .filter(field -> notification.get(field) != null
                                && !notification.get(field).toString().isEmpty())
                        .count();
                assertThat(kinds).as("kinds set on notification %s", notification.get("id")).isEqualTo(1);
            }
        }
    }

    @Then("boolean fields only contain true or false in JSON and 0 or 1 in SQLite")
    public void booleanFieldsAreConsistent() {
        DualDatabase db = database.db();
        for (String[] field : new String[][]{{"bankaccounts", "isDeleted"}, {"notifications", "isRead"}}) {
            assertThat(db.jsonRows(field[0]))
                    .as("JSON %s.%s", field[0], field[1])
                    .allSatisfy(row -> assertThat(row.get(field[1])).isInstanceOf(Boolean.class));
            assertThat(db.sqlRows(field[0]))
                    .as("SQLite %s.%s", field[0], field[1])
                    .allSatisfy(row -> assertThat(RowComparisonUtils.canonical(row.get(field[1]))).isIn("0", "1"));
        }
    }
}
