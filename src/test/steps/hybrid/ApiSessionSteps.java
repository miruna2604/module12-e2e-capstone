package steps.hybrid;

import context.UiContext;
import context.ApiContext;
import framework.api.model.response.LoginResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import framework.ui.support.ApiSessionAuthenticator;

public class ApiSessionSteps {

    private final UiContext ui;
    private final ApiContext api;
    private LoginResponse loginResponse;

    public ApiSessionSteps(UiContext ui, ApiContext api) {
        this.ui = ui;
        this.api = api;
    }

    @Given("a new user is registered and logged in through the API")
    public void newUserIsLoggedInThroughTheApi() {
        loginResponse = api.accounts().registerAndLogin();
    }

    @When("the browser reuses the API login session")
    public void browserReusesTheApiLoginSession() {
        ApiSessionAuthenticator.authenticate(ui.session().context(), ui.page(), loginResponse);
    }
}
