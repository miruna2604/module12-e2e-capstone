package steps.ui;

import context.UiContext;
import framework.testdata.Account;
import context.ScenarioState;
import framework.config.ConfigManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import framework.ui.pages.LoginPage;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginSteps {

    private final UiContext ui;
    private final ScenarioState state;
    private LoginPage loginPage;

    public LoginSteps(UiContext ui, ScenarioState state) {
        this.ui = ui;
        this.state = state;
    }

    @Given("the user opens the login page")
    public void userOpensLoginPage() {
        loginPage = new LoginPage(ui.page()).open();
    }

    @When("the user logs in with configured credentials")
    public void userLogsInWithConfiguredCredentials() {
        ui.homePage(loginPage.login(
                ConfigManager.get("login.username"),
                ConfigManager.get("login.password")));
    }

    @When("the user submits invalid credentials")
    public void userSubmitsInvalidCredentials() {
        loginPage.submitCredentials("missing-user-ui-test", "invalid-password");
        loginPage.waitForErrorMessage();
    }

    @Given("{string} is logged in to the UI")
    public void userIsLoggedInToTheUi(String name) {
        Account account = state.account(name);
        ui.homePage(new LoginPage(ui.page()).open().login(account.username(), account.password()));
    }

    @When("{string} logs in to the UI in a new browser session")
    public void userLogsInToTheUiInANewBrowserSession(String name) {
        ui.session().startNewContext();
        userIsLoggedInToTheUi(name);
    }

    @Then("the home page is displayed")
    public void homePageDisplayed() {
        assertThat(ui.homePage().isHomePageVisible())
                .as("Transaction list should be visible after successful login")
                .isTrue();
    }

    @Then("the logout button is displayed")
    public void logoutButtonDisplayed() {
        assertThat(ui.homePage().isLogoutButtonVisible())
                .as("Logout button should be visible after successful login")
                .isTrue();
    }

    @Then("the invalid login error message is displayed")
    public void invalidLoginErrorMessageIsDisplayed() {
        assertThat(loginPage.getErrorMessageText())
                .as("Invalid login error message")
                .isEqualTo("Username or password is invalid");
    }
}
