package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.ScenarioState;
import framework.api.model.response.LoginResponse;
import framework.testdata.Account;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

/** Creates the users of a scenario and signs them in, and checks the status of the latest API call. */
public class AccountSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;

    public AccountSteps(ApiContext api, ApiResponses responses, ScenarioState state) {
        this.api = api;
        this.responses = responses;
        this.state = state;
    }

    @Given("a registered user {string} with a balance of {long}")
    public void registeredUser(String name, long balance) {
        state.addAccount(name, api.accounts().register(balance));
    }

    @Given("a user {string} with a balance of {long} and a bank account")
    public void userWithBalanceAndBankAccount(String name, long balance) {
        state.addAccount(name, api.accounts().registerWithBankAccount(balance));
    }

    @When("{string} is logged in through the API")
    public void userIsLoggedInThroughTheApi(String name) {
        Account account = state.account(name);
        LoginResponse loginResponse = api.clients().loginApi().login(account.username(), account.password());
        responses.loginResponse(loginResponse);
    }

    @Then("the API response status is {int}")
    public void apiResponseStatusIs(int expectedStatus) {
        assertThat(responses.status()).as("Incorrect status code returned").isEqualTo(expectedStatus);
    }

    @Then("the API response contains no errors")
    public void apiResponseContainsNoErrors() {
        assertThat(responses.graphQlErrors()).as("GraphQL errors").isNull();
    }
}
