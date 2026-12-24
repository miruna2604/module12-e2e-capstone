package steps.hybrid;

import context.ScenarioState;
import context.UiContext;
import framework.testdata.Account;
import framework.ui.pages.UserSettingsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

import context.ApiContext;
import context.ApiResponses;
import io.cucumber.java.en.Given;

public class UserProfileSteps {

    private final UiContext ui;
    private final ScenarioState state;
    private int profileUpdateStatus;
    private final ApiContext api;
    private final ApiResponses responses;

    public UserProfileSteps(UiContext ui, ScenarioState state, ApiContext api, ApiResponses responses) {
        this.ui = ui;
        this.state = state;
        this.api = api;
        this.responses = responses;
    }

    @Given("{string} has a valid phone number {string} set through the API")
    public void userHasValidPhoneNumber(String name, String phoneNumber) {
        int status = api.accounts().setPhoneNumberForUserSettings(state.account(name), phoneNumber);
        responses.status(status);
    }

    @Then("My Account displays the first name {string}")
    public void myAccountDisplaysFirstName(String expectedFirstName) {
        assertThat(new UserSettingsPage(ui.page()).firstName())
                .as("First name displayed in My Account")
                .isEqualTo(expectedFirstName);
    }

    @When("{string} updates their first name to {string} in My Account")
    public void userUpdatesFirstNameInMyAccount(String name, String firstName) {
        Account account = state.account(name);
        profileUpdateStatus = new UserSettingsPage(ui.page())
                .updateFirstName(account.id(), firstName);
    }

    @Then("the browser profile update status is {int}")
    public void browserProfileUpdateStatusIs(int expectedStatus) {
        assertThat(profileUpdateStatus)
                .as("Profile update status returned by the browser")
                .isEqualTo(expectedStatus);
    }
}
