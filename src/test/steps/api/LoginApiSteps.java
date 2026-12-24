package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.DatabaseContext;
import framework.api.model.response.ListBankAccountResponse;
import framework.api.model.response.LoginResponse;
import framework.api.model.response.User;
import framework.config.ConfigManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.SoftAssertions;

import java.util.Map;
import java.util.Optional;

import static framework.sqlDatabase.utils.RowComparisonUtils.canonical;
import static org.assertj.core.api.Assertions.assertThat;

public class LoginApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final DatabaseContext database;
    private String username;
    private String password;

    public LoginApiSteps(ApiContext api, ApiResponses responses, DatabaseContext database) {
        this.api = api;
        this.responses = responses;
        this.database = database;
    }

    @Given("configured API login credentials")
    public void configuredApiLoginCredentials() {
        username = ConfigManager.get("login.username");
        password = ConfigManager.get("login.password");
    }

    @When("the client calls login API")
    public void clientCallsLoginApi() {
        responses.loginResponse(api.clients().loginApi().login(username, password));
    }

    @When("the client attempts login with {string}")
    public void clientAttemptsLoginWithCredential(String credential) {
        String attemptedUsername = username;
        String attemptedPassword = password;

        switch (credential) {
            case "invalid password" -> attemptedPassword = "wrongPassword123";
            case "invalid username" -> attemptedUsername = "nonexistentUser12345";
            case "missing username" -> attemptedUsername = "";
            case "missing password" -> attemptedPassword = "";
            default -> throw new IllegalArgumentException("Unsupported invalid credential: " + credential);
        }

        responses.loginResponse(api.clients().loginApi().login(attemptedUsername, attemptedPassword));
    }

    @Then("the API response contains the configured username")
    public void apiResponseContainsConfiguredUsername() {
        LoginResponse loginResponse = responses.loginResponse();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginResponse.getUser().getUsername()).as("Username").isEqualTo(username);
        softly.assertThat(loginResponse.getUser().getPassword()).as("Password").isNotNull();
        softly.assertAll();
    }

    @Then("the API response contains the user balance stored in the JSON database")
    public void apiResponseContainsTheStoredBalance() {
        User user = responses.loginResponse().getUser();
        Optional<Map<String, Object>> storedUser = database.db().jsonRow("users", user.getId());
        assertThat(storedUser).as("User %s stored in the JSON database", user.getId()).isPresent();
        assertThat(String.valueOf(user.getBalance()))
                .as("Balance")
                .isEqualTo(canonical(storedUser.get().get("balance")));
    }

    @When("the client calls list bank accounts API")
    public void clientCallsListBankAccountsApi() {
        responses.listBankAccountResponse(api.clients().bankAccountApi().listBankAccounts());
    }

    @Then("the bank accounts response contains bank accounts data")
    public void bankAccountsResponseContainsBankAccountsData() {
        ListBankAccountResponse response = responses.listBankAccountResponse();
        assertThat(response).as("Bank accounts response").isNotNull();
        assertThat(response.getData()).as("Bank accounts response data").isNotNull();
        assertThat(response.getData().getListBankAccount()).as("Bank accounts list").isNotNull();
    }

    @Then("the login API error message is {string}")
    public void loginApiErrorMessageIs(String expectedMessage) {
        assertThat(responses.loginResponse().getMessage())
                .as("Login API error message")
                .isEqualTo(expectedMessage);
    }
}
