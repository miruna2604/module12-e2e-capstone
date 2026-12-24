package steps.database;

import context.ApiResponses;
import context.DatabaseContext;
import context.ScenarioState;
import framework.sqlDatabase.support.DualDatabase;
import framework.testdata.Account;
import io.cucumber.java.en.Then;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static framework.sqlDatabase.utils.RowComparisonUtils.canonical;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies in the JSON database and its SQLite mirror what payments created
 * through the API change.
 */
public class PaymentSyncSteps {

    private final DatabaseContext database;
    private final ScenarioState state;
    private final ApiResponses responses;

    public PaymentSyncSteps(DatabaseContext database, ScenarioState state, ApiResponses responses) {
        this.database = database;
        this.state = state;
        this.responses = responses;
    }

    @Then("{string} has {int} bank transfers in both databases")
    public void userHasBankTransfers(String name, int expectedCount) {
        DualDatabase db = database.db();
        String userId = state.account(name).id();
        db.await("bank transfers of " + name, () -> {
            List<String> problems = new ArrayList<>();
            int json = db.jsonRowsWhere("banktransfers", "userId", userId).size();
            int sql = db.sqlRowsWhere("banktransfers", "userId", userId).size();
            if (json != expectedCount || sql != expectedCount) {
                problems.add("expected " + expectedCount + " but JSON=" + json + " SQLite=" + sql);
            }
            return problems;
        });
    }

    @Then("a bank transfer of {int} cents of type {string} for {string} is stored in both databases")
    public void bankTransferIsStored(int cents, String type, String name) {
        List<Map<String, Object>> transfers = database.db().awaitRowsInBoth("banktransfers", "transactionId",
                state.transactionId(), 1);
        assertThat(canonical(transfers.get(0).get("userId"))).isEqualTo(state.account(name).id());
        assertThat(canonical(transfers.get(0).get("type"))).isEqualTo(type);
        assertThat(canonical(transfers.get(0).get("amount"))).isEqualTo(String.valueOf(cents));
    }

    @Then("the balances of {string} and {string} reflect the payments in both databases")
    public void balancesReflectThePayments(String senderName, String receiverName) {
        DualDatabase db = database.db();
        Account sender = state.account(senderName);
        Account receiver = state.account(receiverName);
        long paid = responses.transactionResponses().stream()
                .mapToLong(response -> response.getTransaction().getAmount())
                .sum();
        String senderBalance = String.valueOf(sender.request().getBalance() - paid);
        String receiverBalance = String.valueOf(receiver.request().getBalance() + paid);

        db.awaitRowInBoth("users", sender.id(), row -> senderBalance.equals(canonical(row.get("balance"))));
        db.awaitRowInBoth("users", receiver.id(), row -> receiverBalance.equals(canonical(row.get("balance"))));
        db.assertFieldsInBoth("users", sender.id(), Map.of("balance", senderBalance));
        db.assertFieldsInBoth("users", receiver.id(), Map.of("balance", receiverBalance));
    }

    @Then("{int} transactions from {string} with the amounts {string} are stored in both databases")
    public void transactionsAreStored(int count, String senderName, String amounts) {
        List<Map<String, Object>> transactions = database.db().awaitRowsInBoth("transactions", "senderId",
                state.account(senderName).id(), count);
        assertThat(transactions).extracting(row -> canonical(row.get("amount")))
                .containsExactlyInAnyOrderElementsOf(List.of(amounts.split(",\\s*")));
    }

    @Then("{string} has {int} notifications in both databases")
    public void userHasNotifications(String name, int count) {
        database.db().awaitRowsInBoth("notifications", "userId", state.account(name).id(), count);
    }

    @Then("the transaction has {int} notifications in both databases")
    public void transactionHasNotifications(int count) {
        database.db().awaitRowsInBoth("notifications", "transactionId", state.transactionId(), count);
    }

    @Then("no transactions from {string} are stored in both databases")
    public void noTransactionsFromUserAreStored(String senderName) {
        database.db().awaitRowsInBoth(
                "transactions", "senderId", state.account(senderName).id(), 0);
    }
}
