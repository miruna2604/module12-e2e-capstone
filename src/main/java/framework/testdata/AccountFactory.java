package framework.testdata;

import framework.api.model.request.CreateBankAccountRequest;
import framework.api.model.request.CreateTransactionRequest;
import framework.api.model.request.CreateUserRequest;
import framework.api.model.response.CreateTransactionResponse;
import framework.api.model.response.CreateUserResponse;
import framework.api.model.response.LoginResponse;
import framework.api.ApiClients;
import framework.apiConfigs.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import framework.api.model.request.UpdateUserRequest;
import framework.api.model.response.RawApiResponse;

/**
 * Prepares test data through the API, so UI scenarios start from a known state.
 */
public class AccountFactory {

    private final ApiClients api;

    public AccountFactory(ApiClients api) {
        this.api = api;
    }

    public Account register(long balance) {
        return register(new CreateUserRequest(balance));
    }

    /**
     * Registers a user with a bank account, so the UI shows no onboarding dialog
     * after sign-in.
     */
    public Account registerWithBankAccount(long balance) {
        Account account = register(balance);
        login(account);
        assertThat(api.bankAccountApi().createBankAccount(
                new CreateBankAccountRequest(account.id(), "Setup Bank", "123456789", "987654321")).getErrors())
                .as("bank account creation errors")
                .isNull();
        return account;
    }

    public LoginResponse login(Account account) {
        return login(account.username(), account.password());
    }

    /** Registers a new user and signs it in through the API. */
    public LoginResponse registerAndLogin() {
        Account account = register(0L);
        LoginResponse loginResponse = login(account);
        assertThat(loginResponse.getConnectSidCookie()).as("session cookie").isNotNull();
        return loginResponse;
    }

    /**
     * Makes a payment as the sender and returns the id of the created transaction.
     */
    public String pay(Account sender, Account receiver, String amountInUnits, String description) {
        login(sender);
        CreateTransactionResponse response = api.transactionApi().createTransaction(new CreateTransactionRequest(
                "payment", amountInUnits, description, sender.id(), receiver.id()));
        assertThat(response.getStatusCode()).as("create transaction status").isEqualTo(HttpStatus.OK.getCode());
        return response.getTransaction().getId();
    }

    public int setPhoneNumberForUserSettings(Account account, String phoneNumber) {
        RawApiResponse profileResponse = api.userApi().getUserById(account.id());

        assertThat(profileResponse.statusCode())
                .as("Current user profile should be readable before setting the phone number")
                .isEqualTo(HttpStatus.OK.getCode());

        JsonObject user = JsonParser.parseString(profileResponse.body())
                .getAsJsonObject()
                .getAsJsonObject("user");

        UpdateUserRequest request = new UpdateUserRequest();
        request.setId(account.id());
        request.setFirstName(account.request().getFirstName());
        request.setLastName(account.request().getLastName());
        request.setEmail(account.request().getEmail());
        request.setPhoneNumber(phoneNumber);

        if (user.has("defaultPrivacyLevel") && !user.get("defaultPrivacyLevel").isJsonNull()) {
            request.setDefaultPrivacyLevel(user.get("defaultPrivacyLevel").getAsString());
        }

        return api.userApi().updateUserWithStatus(request);
    }

    private Account register(CreateUserRequest request) {
        CreateUserResponse response = api.userApi().createUser(request);
        assertThat(response.getStatusCode()).as("create user status").isEqualTo(HttpStatus.CREATED.getCode());
        assertThat(response.getUser()).as("created user").isNotNull();
        return new Account(request, response.getUser().getId());
    }

    private LoginResponse login(String username, String password) {
        LoginResponse response = api.loginApi().login(username, password);
        assertThat(response.getStatusCode()).as("API login status").isEqualTo(HttpStatus.OK.getCode());
        assertThat(response.getUser()).as("logged-in user").isNotNull();
        return response;
    }
}
