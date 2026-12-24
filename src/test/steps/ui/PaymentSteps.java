package steps.ui;

import context.ScenarioState;
import context.UiContext;
import framework.testdata.Account;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import framework.ui.pages.NewTransactionPage;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentSteps {

    private final UiContext ui;
    private final ScenarioState state;

    public PaymentSteps(UiContext ui, ScenarioState state) {
        this.ui = ui;
        this.state = state;
    }

    @When("{string} pays {string} {int} with the description {string}")
    public void userPaysUser(String payerName, String receiverName, int amount, String description) {
        Account receiver = state.account(receiverName);
        new NewTransactionPage(ui.page()).open()
                .pay(receiver.firstName(), receiver.id(), String.valueOf(amount), description);
    }

    @When("{string} requests {int} from {string} with the description {string}")
    public void userRequestsMoneyFromUser(String requesterName, int amount, String payerName, String description) {
        Account payer = state.account(payerName);
        new NewTransactionPage(ui.page()).open()
                .request(payer.firstName(), payer.id(), String.valueOf(amount), description);
    }

    @Then("the payment confirmation is displayed")
    public void paymentConfirmationIsDisplayed() {
        assertThat(new NewTransactionPage(ui.page()).isConfirmationVisible())
                .as("The confirmation with a link back to the transactions should be visible after the payment")
                .isTrue();
    }

    @Then("the user remains on the new transaction page")
    public void userRemainsOnNewTransactionPage() {
        assertThat(new NewTransactionPage(ui.page()).isOnNewTransactionPage())
                .as("User should remain on the new transaction page after payment")
                .isTrue();
    }

    @Then("the payment completion message is displayed for description {string}")
    public void paymentCompletionMessageIsDisplayed(String description) {
        assertThat(new NewTransactionPage(ui.page()).isPaymentCompletionMessageVisible(description))
                .as("Payment completion message should be visible")
                .isTrue();
    }

    @Then("the create-another-transaction option is displayed")
    public void createAnotherTransactionOptionIsDisplayed() {
        assertThat(new NewTransactionPage(ui.page()).isCreateAnotherTransactionVisible())
                .as("Create Another Transaction option should be visible")
                .isTrue();
    }
}
