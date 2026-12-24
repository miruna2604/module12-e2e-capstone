package steps.database;

import context.DatabaseContext;
import context.ScenarioState;
import framework.sqlDatabase.support.DualDatabase;
import io.cucumber.java.en.Then;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies in the JSON database and its SQLite mirror what adding and removing contacts changes. */
public class ContactSyncSteps {

    private final DatabaseContext database;
    private final ScenarioState state;
    private Map<String, Object> ownerBeforeRemoval;
    private Map<String, Object> contactBeforeRemoval;
    private Map<String, Object> transactionBeforeRemoval;

    public ContactSyncSteps(DatabaseContext database, ScenarioState state) {
        this.database = database;
        this.state = state;
    }

    @Then("the contact of {string} with {string} is stored in both databases")
    public void contactIsStored(String ownerName, String contactName) {
        database.db().awaitRowInBoth("contacts", state.contactId());
        database.db().assertFieldsInBoth("contacts", state.contactId(), Map.of(
                "userId", state.account(ownerName).id(),
                "contactUserId", state.account(contactName).id()));
    }

    @Then("the contact is absent from both databases")
    public void contactIsAbsent() {
        database.db().awaitRowAbsentInBoth("contacts", state.contactId());
    }

    @Then("the users and completed transaction are recorded before contact removal")
    public void usersAndTransactionAreRecordedBeforeRemoval() {
        DualDatabase db = database.db();
        ownerBeforeRemoval = db.awaitRowInBoth("users", state.account("owner").id(), null);
        contactBeforeRemoval = db.awaitRowInBoth("users", state.account("contact").id(), null);
        transactionBeforeRemoval = db.awaitRowInBoth("transactions", state.transactionId(),
                row -> "complete".equals(row.get("status")));
    }

    @Then("the users and completed transaction remain unchanged in both databases")
    public void usersAndTransactionRemainUnchanged() {
        DualDatabase db = database.db();
        assertThat(db.awaitRowInBoth("users", state.account("owner").id(), null))
                .as("Owner remains unchanged after contact removal")
                .isEqualTo(ownerBeforeRemoval);
        assertThat(db.awaitRowInBoth("users", state.account("contact").id(), null))
                .as("Contact user remains unchanged after contact removal")
                .isEqualTo(contactBeforeRemoval);
        assertThat(db.awaitRowInBoth("transactions", state.transactionId(),
                row -> "complete".equals(row.get("status"))))
                .as("Completed transaction remains unchanged after contact removal")
                .isEqualTo(transactionBeforeRemoval);
    }
}
