package steps.database;

import context.DatabaseContext;
import context.ScenarioState;
import context.UiContext;
import framework.testdata.Account;
import framework.sqlDatabase.support.DualDatabase;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import framework.ui.pages.NotificationsPage;
import framework.ui.pages.TransactionDetailPage;

import java.util.List;
import java.util.Map;

import static framework.sqlDatabase.utils.RowComparisonUtils.canonical;
import static org.assertj.core.api.Assertions.assertThat;

/** Verifies in the JSON database and its SQLite mirror what payments, requests, likes and comments change. */
public class TransactionSyncSteps {

    private final UiContext ui;
    private final DatabaseContext database;
    private final ScenarioState state;

    public TransactionSyncSteps(UiContext ui, DatabaseContext database, ScenarioState state) {
        this.ui = ui;
        this.database = database;
        this.state = state;
    }

    @When("{string} accepts the request in the UI")
    public void userAcceptsTheRequest(String name) {
        new TransactionDetailPage(ui.page(), state.transactionId()).open().acceptRequest();
    }

    @When("{string} rejects the request in the UI")
    public void userRejectsTheRequest(String name) {
        new TransactionDetailPage(ui.page(), state.transactionId()).open().rejectRequest();
    }

    @When("{string} likes the transaction in the UI")
    public void userLikesTheTransaction(String name) {
        new TransactionDetailPage(ui.page(), state.transactionId()).open().like();
    }

    @When("{string} comments {string} on the transaction in the UI")
    public void userCommentsOnTheTransaction(String name, String comment) {
        new TransactionDetailPage(ui.page(), state.transactionId()).open().comment(comment);
    }

    @When("{string} marks the notification as read in the UI")
    public void userMarksTheNotificationAsRead(String name) {
        new NotificationsPage(ui.page()).open().markAsRead(state.notificationId());
    }

    @Then("a completed payment from {string} to {string} of {int} cents with the description {string} is stored in both databases")
    public void completedPaymentIsStored(String senderName, String receiverName, int cents, String description) {
        DualDatabase db = database.db();
        Account sender = state.account(senderName);
        Account receiver = state.account(receiverName);

        String transactionId = identifyTransactionOf(sender);
        db.awaitRowInBoth("transactions", transactionId, row -> "complete".equals(row.get("status")));
        db.assertFieldsInBoth("transactions", transactionId, Map.of(
                "senderId", sender.id(),
                "receiverId", receiver.id(),
                "amount", String.valueOf(cents),
                "description", description,
                "status", "complete"));
    }

    @Then("a pending request from {string} to {string} of {int} cents is stored in both databases")
    public void pendingRequestIsStored(String requesterName, String payerName, int cents) {
        Account requester = state.account(requesterName);
        Account payer = state.account(payerName);

        String transactionId = identifyTransactionOf(requester);
        database.db().assertFieldsInBoth("transactions", transactionId, Map.of(
                "receiverId", payer.id(),
                "amount", String.valueOf(cents),
                "status", "pending",
                "requestStatus", "pending"));
    }

    @Then("the request is stored as accepted and complete in both databases")
    public void requestIsStoredAsAccepted() {
        DualDatabase db = database.db();
        db.awaitRowInBoth("transactions", state.transactionId(), row -> "complete".equals(row.get("status")));
        db.assertFieldsInBoth("transactions", state.transactionId(), Map.of(
                "status", "complete",
                "requestStatus", "accepted"));
    }

    @Then("the request is stored as rejected and complete in both databases")
    public void requestIsStoredAsRejected() {
        DualDatabase db = database.db();
        db.awaitRowInBoth("transactions", state.transactionId(),
                row -> "rejected".equals(row.get("requestStatus")));
        db.assertFieldsInBoth("transactions", state.transactionId(), Map.of(
                "status", "complete",
                "requestStatus", "rejected"));
    }

    @Then("the balance of {string} is {long} in both databases")
    public void balanceIsStored(String name, long balance) {
        DualDatabase db = database.db();
        String userId = state.account(name).id();
        String expected = String.valueOf(balance);
        db.awaitRowInBoth("users", userId, row -> expected.equals(canonical(row.get("balance"))));
        db.assertFieldsInBoth("users", userId, Map.of("balance", expected));
    }

    @Then("{string} has a {string} notification for the transaction in both databases")
    public void notificationForTransactionIsStored(String name, String status) {
        List<Map<String, Object>> notifications =
                database.db().awaitRowsInBoth("notifications", "transactionId", state.transactionId(), 1);
        assertThat(canonical(notifications.get(0).get("userId"))).isEqualTo(state.account(name).id());
        assertThat(canonical(notifications.get(0).get("status"))).isEqualTo(status);
    }

    @Then("a like by {string} on the transaction is stored in both databases with {int} notifications")
    public void likeIsStored(String name, int notificationCount) {
        DualDatabase db = database.db();
        List<Map<String, Object>> likes = db.awaitRowsInBoth("likes", "transactionId", state.transactionId(), 1);
        String likeId = canonical(likes.get(0).get("id"));
        state.likeId(likeId);
        db.assertFieldsInBoth("likes", likeId, Map.of(
                "userId", state.account(name).id(),
                "transactionId", state.transactionId()));
        db.awaitRowsInBoth("notifications", "likeId", likeId, notificationCount);
    }

    @Then("the comment {string} by {string} on the transaction is stored in both databases with {int} notifications")
    public void commentIsStored(String comment, String name, int notificationCount) {
        DualDatabase db = database.db();
        List<Map<String, Object>> comments = db.awaitRowsInBoth("comments", "transactionId", state.transactionId(), 1);
        String commentId = canonical(comments.get(0).get("id"));
        state.commentId(commentId);
        db.assertFieldsInBoth("comments", commentId, Map.of(
                "userId", state.account(name).id(),
                "transactionId", state.transactionId(),
                "content", comment));
        db.awaitRowsInBoth("notifications", "commentId", commentId, notificationCount);
    }

    @Given("the notification of {string} for the transaction is stored as unread in both databases")
    public void notificationIsStoredAsUnread(String name) {
        DualDatabase db = database.db();
        List<Map<String, Object>> notifications =
                db.awaitRowsInBoth("notifications", "transactionId", state.transactionId(), 1);
        state.notificationId(canonical(notifications.get(0).get("id")));
        db.assertFieldsInBoth("notifications", state.notificationId(), Map.of(
                "userId", state.account(name).id(),
                "isRead", "0"));
    }

    @Then("the notification is stored as read in both databases")
    public void notificationIsStoredAsRead() {
        DualDatabase db = database.db();
        db.awaitRowInBoth("notifications", state.notificationId(), row -> Boolean.TRUE.equals(row.get("isRead")));
        db.assertFieldsInBoth("notifications", state.notificationId(), Map.of("isRead", "1"));
    }

    private String identifyTransactionOf(Account sender) {
        List<Map<String, Object>> transactions =
                database.db().awaitRowsInBoth("transactions", "senderId", sender.id(), 1);
        state.transactionId(canonical(transactions.get(0).get("id")));
        return state.transactionId();
    }

    @Then("the notifications of the like are addressed to {string} and {string} in both databases")
    public void likeNotificationsAreAddressed(String firstName, String secondName) {
        List<Map<String, Object>> notifications =
                database.db().awaitRowsInBoth("notifications", "likeId", state.likeId(), 2);
        assertThat(notifications).extracting(row -> canonical(row.get("userId")))
                .containsExactlyInAnyOrder(state.account(firstName).id(), state.account(secondName).id());
        assertThat(notifications).extracting(row -> canonical(row.get("transactionId")))
                .containsOnly(state.transactionId());
    }

    @Then("the notifications of the comment are addressed to {string} and {string} in both databases")
    public void commentNotificationsAreAddressed(String firstName, String secondName) {
        List<Map<String, Object>> notifications =
                database.db().awaitRowsInBoth("notifications", "commentId", state.commentId(), 2);
        assertThat(notifications).extracting(row -> canonical(row.get("userId")))
                .containsExactlyInAnyOrder(state.account(firstName).id(), state.account(secondName).id());
        assertThat(notifications).extracting(row -> canonical(row.get("transactionId")))
                .containsOnly(state.transactionId());
    }
}
