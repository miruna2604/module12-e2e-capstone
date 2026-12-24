package steps.database;

import framework.api.model.request.CreateUserRequest;
import framework.ui.pages.UserSettingsPage;
import context.DatabaseContext;
import context.ScenarioState;
import context.UiContext;
import framework.testdata.Account;
import context.ApiContext;
import framework.sqlDatabase.support.DualDatabase;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import framework.ui.pages.BankAccountsPage;
import framework.ui.pages.LoginPage;
import framework.ui.pages.OnboardingDialog;
import framework.ui.pages.SignUpPage;

import java.util.List;
import java.util.Map;

import static framework.sqlDatabase.utils.RowComparisonUtils.canonical;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies in the JSON database and its SQLite mirror what sign-ups and bank
 * accounts change.
 */
public class UserSyncSteps {

    private final UiContext ui;
    private final DatabaseContext database;
    private final ScenarioState state;
    private final ApiContext api;
    private CreateUserRequest signedUpUser;
    private long recordedJsonUsers;
    private long recordedSqlUsers;
    private SignUpPage signUpPage;

    public UserSyncSteps(UiContext ui, DatabaseContext database, ScenarioState state, ApiContext api) {
        this.ui = ui;
        this.database = database;
        this.state = state;
        this.api = api;
    }

    @When("a new user signs up in the UI")
    public void newUserSignsUp() {
        signedUpUser = new CreateUserRequest();
        new SignUpPage(ui.page()).signUp(
                signedUpUser.getFirstName(), signedUpUser.getLastName(),
                signedUpUser.getUsername(), signedUpUser.getPassword());
    }

    @When("{string} signs in and creates the bank account {string} with routing number {string} and account number {string} in the onboarding dialog")
    public void userCreatesBankAccountInOnboarding(String name, String bankName, String routingNumber,
            String accountNumber) {
        Account account = state.account(name);
        new LoginPage(ui.page()).open().submitCredentials(account.username(), account.password());
        new OnboardingDialog(ui.page()).createBankAccount(bankName, routingNumber, accountNumber);
    }

    @When("{string} deletes the bank account in the UI")
    public void userDeletesTheBankAccount(String name) {
        new BankAccountsPage(ui.page()).open().delete(state.bankAccountId());
    }

    @Then("the new user is stored in both databases with a balance of {long}")
    public void newUserIsStored(long balance) {
        DualDatabase db = database.db();
        List<Map<String, Object>> users = db.awaitRowsInBoth("users", "username", signedUpUser.getUsername(), 1);
        db.assertFieldsInBoth("users", canonical(users.get(0).get("id")), Map.of(
                "firstName", signedUpUser.getFirstName(),
                "lastName", signedUpUser.getLastName(),
                "username", signedUpUser.getUsername(),
                "balance", String.valueOf(balance)));
    }

    @Given("the bank account of {string} is stored in both databases")
    public void bankAccountIsStored(String name) {
        List<Map<String, Object>> bankAccounts = database.db().awaitRowsInBoth("bankaccounts", "userId",
                state.account(name).id(), 1);
        state.bankAccountId(canonical(bankAccounts.get(0).get("id")));
    }

    @Then("the bank account of {string} is stored in both databases as {string} with routing number {string} and account number {string}")
    public void createdBankAccountIsStored(String name, String bankName, String routingNumber, String accountNumber) {
        bankAccountIsStored(name);
        database.db().assertFieldsInBoth("bankaccounts", state.bankAccountId(), Map.of(
                "bankName", bankName,
                "routingNumber", routingNumber,
                "accountNumber", accountNumber,
                "isDeleted", "0"));
    }

    @Then("the bank account is marked as deleted in both databases")
    public void bankAccountIsMarkedAsDeleted() {
        DualDatabase db = database.db();
        db.awaitRowInBoth("bankaccounts", state.bankAccountId(), row -> Boolean.TRUE.equals(row.get("isDeleted")));
        db.assertFieldsInBoth("bankaccounts", state.bankAccountId(), Map.of("isDeleted", "1"));
    }

    @Given("the number of users in both databases is recorded")
    public void numberOfUsersIsRecorded() {
        DualDatabase db = database.db();
        db.awaitTableInSync("users");
        recordedJsonUsers = db.jsonCount("users");
        recordedSqlUsers = db.sqlCount("users");
    }

    @Then("the number of users in both databases is unchanged")
    public void numberOfUsersIsUnchanged() {
        DualDatabase db = database.db();
        db.awaitTableInSync("users");
        assertThat(db.jsonCount("users")).as("JSON users").isEqualTo(recordedJsonUsers);
        assertThat(db.sqlCount("users")).as("SQLite users").isEqualTo(recordedSqlUsers);
    }

    @Then("the user {string} is stored in both databases with the same names, email, balance and a hashed password")
    public void createdUserIsStored(String name) {
        DualDatabase db = database.db();
        Account account = state.account(name);
        db.awaitRowInBoth("users", account.id());

        db.assertFieldsInBoth("users", account.id(), Map.of(
                "firstName", account.request().getFirstName(),
                "lastName", account.request().getLastName(),
                "username", account.username(),
                "email", account.request().getEmail(),
                "balance", String.valueOf(account.request().getBalance())));
        for (Map<String, Object> row : db.rowsInBoth("users", account.id())) {
            assertThat(String.valueOf(row.get("password")))
                    .as("password must be stored hashed")
                    .startsWith("$2")
                    .isNotEqualTo(account.password());
        }
    }

    @Then("the updated profile of {string} is stored in both databases with first name {string}, last name {string}, phone number {string} and privacy level {string}")
    public void updatedProfileIsStored(String name, String firstName, String lastName, String phoneNumber,
            String privacyLevel) {
        DualDatabase db = database.db();
        Account account = state.account(name);
        db.awaitRowInBoth("users", account.id(), row -> firstName.equals(row.get("firstName")));

        db.assertFieldsInBoth("users", account.id(), Map.of(
                "firstName", firstName,
                "lastName", lastName,
                "email", account.updatedEmail(),
                "phoneNumber", phoneNumber,
                "defaultPrivacyLevel", privacyLevel,
                "username", account.username()));
    }

    @Given("the signup form is completed with valid details and a password")
    public void signupFormIsCompletedWithValidDetailsAndPassword() {
        signedUpUser = new CreateUserRequest();
        signUpPage = new SignUpPage(ui.page());

        signUpPage.open();
        signUpPage.enterDetails(
                signedUpUser.getFirstName(),
                signedUpUser.getLastName(),
                signedUpUser.getUsername(),
                signedUpUser.getPassword());
    }

    @When("the user confirms with a different password")
    public void userConfirmsWithDifferentPassword() {
        signUpPage.confirmPassword(signedUpUser.getPassword() + "-different");
    }

    @Then("the password mismatch message is displayed")
    public void passwordMismatchMessageIsDisplayed() {
        assertThat(signUpPage.isPasswordMismatchMessageVisible())
                .as("A password mismatch message should be displayed")
                .isTrue();
    }

    @Then("the signup button is disabled")
    public void signupButtonIsDisabled() {
        assertThat(signUpPage.isSignupButtonDisabled())
                .as("The signup button should be disabled when the passwords do not match")
                .isTrue();
    }

    @Then("the user is absent from both databases")
    public void userIsAbsentFromBothDatabases() {
        database.db().awaitRowsInBoth(
                "users",
                "username",
                signedUpUser.getUsername(),
                0);
    }

    @When("{string} updates their profile settings in the UI")
    public void userUpdatesTheirProfileSettingsInTheUi(String name) {
        Account account = state.account(name);
        String updatedFirstName = "Updated" + account.username();
        String phoneNumber = "555-010-1234";

        new UserSettingsPage(ui.page()).open().updateProfile(
                updatedFirstName,
                account.request().getLastName(),
                account.request().getEmail(),
                phoneNumber);
    }

    @Then("{string} has updated profile settings stored in both databases")
    public void updatedProfileSettingsAreStoredInBothDatabases(String name) {
        Account account = state.account(name);
        String updatedFirstName = "Updated" + account.username();
        String phoneNumber = "555-010-1234";

        DualDatabase db = database.db();
        db.awaitRowInBoth("users", account.id(),
                row -> updatedFirstName.equals(row.get("firstName")));
        db.assertFieldsInBoth("users", account.id(), Map.of(
                "firstName", updatedFirstName,
                "lastName", account.request().getLastName(),
                "email", account.request().getEmail(),
                "phoneNumber", phoneNumber));
    }

}
