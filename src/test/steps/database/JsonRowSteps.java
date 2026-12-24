package steps.database;

import context.ApiResponses;
import context.ScenarioState;
import framework.api.validations.database.NotificationTableVerifications;
import framework.api.validations.database.TransactionTableValidations;
import framework.api.validations.database.UserTableValidations;
import framework.databaseUtils.model.LikeRow;
import framework.databaseUtils.model.UserRow;
import framework.databaseUtils.tables.LikeTable;
import framework.databaseUtils.tables.NotificationTable;
import framework.databaseUtils.tables.TransactionTable;
import framework.databaseUtils.tables.UsersTable;
import framework.testdata.Account;
import io.cucumber.java.en.Then;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Validates the complete rows stored in the JSON database, including ids, UUIDs and timestamps. */
public class JsonRowSteps {

    private final ScenarioState state;
    private final ApiResponses responses;

    public JsonRowSteps(ScenarioState state, ApiResponses responses) {
        this.state = state;
        this.responses = responses;
    }

    @Then("the JSON database holds {int} complete payments of {int} cents from {string} to {string}")
    public void paymentsAreStored(int count, int cents, String senderName, String receiverName) {
        Account sender = state.account(senderName);
        Account receiver = state.account(receiverName);
        TransactionTableValidations.validateTableRows(
                new TransactionTable().getRowsForId(sender.id()), count, cents, responses.paymentDescription(),
                sender.id(), receiver.id());
    }

    @Then("the notifications of {string} in the JSON database match the payments and likes")
    public void notificationsMatch(String receiverName) {
        Account receiver = state.account(receiverName);
        NotificationTableVerifications.validateTableRows(
                new NotificationTable().getRowsForId(receiver.id()), receiver.id(),
                Set.copyOf(responses.transactionIds()), Set.copyOf(responses.likedTransactionIds()));
    }

    @Then("the likes of {string} in the JSON database match the liked payments")
    public void likesMatch(String senderName) {
        List<LikeRow> likeRows = new LikeTable().getRowsForId(state.account(senderName).id());
        assertThat(likeRows).as("Like row count for sender").hasSize(responses.likedTransactionIds().size());
        Set<String> persistedLikedTransactionIds = likeRows.stream()
                .map(LikeRow::getTransactionId)
                .collect(Collectors.toSet());
        assertThat(persistedLikedTransactionIds)
                .as("Persisted likes compared with the liked transactions")
                .isEqualTo(Set.copyOf(responses.likedTransactionIds()));
    }

    @Then("the stored data of {string} is unchanged in the JSON database")
    public void userDataIsUnchanged(String name) {
        Account account = state.account(name);
        List<UserRow> rows = new UsersTable().getRowsForId(account.username());
        assertThat(rows).as("Database rows for %s", account.username()).hasSize(1);
        UserTableValidations.validateTableRows(rows.get(0), account.request(), account.request().getBalance());
    }
}
