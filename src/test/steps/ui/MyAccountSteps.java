package steps.ui;

import context.UiContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import framework.ui.pages.MyAccountPage;

import static org.assertj.core.api.Assertions.assertThat;

public class MyAccountSteps {

    private final UiContext ui;

    public MyAccountSteps(UiContext ui) {
        this.ui = ui;
    }

    @When("the user navigates to My Account")
    public void userNavigatesToMyAccount() {
        ui.homePage().navigateToMyAccount();
    }

    @Then("the My Account page is displayed")
    public void myAccountPageIsDisplayed() {
        assertThat(new MyAccountPage(ui.page()).isMyAccountPageVisible())
                .as("My Account page should be visible")
                .isTrue();
    }
}
