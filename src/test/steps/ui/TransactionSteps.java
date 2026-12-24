package steps.ui;

import context.ScenarioState;
import context.UiContext;
import framework.testdata.Account;
import framework.ui.pages.TransactionDetailPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.SoftAssertions;
import framework.ui.pages.NewTransactionPage;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionSteps {

    private final UiContext ui;
    private final ScenarioState state;
    private TransactionDetailPage transactionDetailPage;

    public TransactionSteps(UiContext ui, ScenarioState state) {
        this.ui = ui;
        this.state = state;
    }

    @When("{string} opens their transaction with description {string} in Mine")
    public void userOpensTheirTransactionInMine(String userName, String description) {
        state.account(userName);
        new NewTransactionPage(ui.page()).returnToTransactions();
        ui.homePage().navigateToMine();
        transactionDetailPage = ui.homePage().openTransaction(description);
    }

    @Then("the transaction details show {string} as recipient, description {string}, and amount {string}")
    public void transactionDetailsAreDisplayed(String receiverName, String description, String amount) {
        Account receiver = state.account(receiverName);
        String expectedRecipient = receiver.firstName() + " " + receiver.request().getLastName();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(transactionDetailPage.recipient())
                .as("Transaction recipient")
                .isEqualTo(expectedRecipient);
        softly.assertThat(transactionDetailPage.description())
                .as("Transaction description")
                .isEqualTo(description);
        softly.assertThat(transactionDetailPage.amount())
                .as("Transaction amount")
                .isEqualTo(amount);
        softly.assertAll();
    }

    @When("{string} comments {string} on the transaction in Mine")
    public void userCommentsOnTransactionInMine(String userName, String comment) {
        state.account(userName);
        transactionDetailPage.comment(comment);
    }

    @Then("the comment {string} is visible on the transaction")
    public void commentIsVisibleOnTransaction(String comment) {
        assertThat(transactionDetailPage.hasComment(comment))
                .as("The new comment should appear in the transaction comments")
                .isTrue();
    }
}
