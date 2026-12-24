package steps.ui;

import context.UiContext;
import framework.ui.pages.NewTransactionPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.SoftAssertions;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionAccessibilitySteps {

    private final UiContext ui;
    private NewTransactionPage transactionPage;

    public TransactionAccessibilitySteps(UiContext ui) {
        this.ui = ui;
    }

    @When("the user selects the first recipient in the new transaction form")
    public void userSelectsFirstRecipient() {
        transactionPage = new NewTransactionPage(ui.page()).open().selectFirstRecipient();
    }

    @Then("the amount field has keyboard focus")
    public void amountFieldHasKeyboardFocus() {
        assertThat(transactionPage.activeControlTestId())
                .as("The amount field should receive keyboard focus")
                .isEqualTo("transaction-create-amount-input");
    }

    @When("the user types {string} and presses Tab")
    public void userTypesAndPressesTab(String text) {
        transactionPage.typeAndPressTab(text);
    }

    @Then("the note field has keyboard focus")
    public void noteFieldHasKeyboardFocus() {
        assertThat(transactionPage.activeControlTestId())
                .as("Tab should move focus to the note field")
                .isEqualTo("transaction-create-description-input");
    }

    @Then("the Request button has keyboard focus")
    public void requestButtonHasKeyboardFocus() {
        assertThat(transactionPage.activeControlTestId())
                .as("Tab should move focus to the Request button")
                .isEqualTo("transaction-create-submit-request");
    }

    @When("the user presses Enter to submit the request")
    public void userPressesEnterToSubmitRequest() {
        transactionPage.pressEnter();
    }

    @Then("the request confirmation is displayed")
    public void requestConfirmationIsDisplayed() {
        transactionPage.waitForConfirmation();
        assertThat(transactionPage.isConfirmationVisible())
                .as("The request should be submitted using the keyboard")
                .isTrue();
    }

    @Then("the transaction fields have accessible labels")
    public void transactionFieldsHaveAccessibleLabels() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(transactionPage.accessibleLabelCount("Amount"))
                .as("Field count for accessible label Amount")
                .isEqualTo(1);
        softly.assertThat(transactionPage.accessibleLabelCount("Add a note"))
                .as("Field count for accessible label Add a note")
                .isEqualTo(1);
        softly.assertAll();
    }
}
