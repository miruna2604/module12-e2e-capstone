package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.DatabaseContext;
import context.ScenarioState;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import framework.api.model.request.CreateUserRequest;
import framework.api.model.request.UpdateUserRequest;
import framework.api.model.response.CreateUserResponse;
import framework.api.model.response.LoginResponse;
import framework.api.model.response.RawApiResponse;
import framework.api.model.response.User;
import framework.api.model.response.UsersResponse;
import framework.testdata.Account;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.SoftAssertions;

import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

public class UserApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;
    private final DatabaseContext database;
    private UsersResponse anonymousUsersResponse;
    private CreateUserRequest numericFirstNameRequest;
    private RawApiResponse numericFirstNameResponse;
    private RawApiResponse userResponse;
    private RawApiResponse publicProfileResponse;
    private RawApiResponse isolatedAuthResponse;

    public UserApiSteps(ApiContext api, ApiResponses responses, ScenarioState state, DatabaseContext database) {
        this.api = api;
        this.responses = responses;
        this.state = state;
        this.database = database;
    }

    @When("a new user {string} is created through the API")
    public void newUserIsCreated(String name) {
        createUser(name, new CreateUserRequest());
    }

    @When("a user {string} named {string} {string} with a balance of {long} is created through the API")
    public void namedUserIsCreated(String name, String firstName, String lastName, long balance) {
        CreateUserRequest request = new CreateUserRequest(balance);
        request.setFirstName(firstName);
        request.setLastName(lastName);
        createUser(name, request);
    }

    @When("a user without first name, last name, password and balance is created through the API")
    public void incompleteUserIsCreated() {
        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName(null);
        request.setLastName(null);
        request.setPassword(null);
        request.setBalance(null);
        responses.createUserResponse(api.clients().userApi().createUser(request));
    }

    @When("{string} updates only the email through the API")
    public void userUpdatesOnlyTheEmail(String name) {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setId(state.account(name).id());
        request.setEmail("rejected-update@example.com");
        responses.status(api.clients().userApi().updateUserWithStatus(request));
    }

    @When("{string} updates the first name of {string} through the API")
    public void userUpdatesTheFirstNameOfAnotherUser(String name, String victimName) {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setId(state.account(victimName).id());
        request.setFirstName("unauthorized-" + state.account(name).username());
        responses.status(api.clients().userApi().updateUserWithStatus(request));
    }

    @When("{string} updates the profile through the API with first name {string}, last name {string}, phone number {string} and privacy level {string}")
    public void userUpdatesTheProfile(String name, String firstName, String lastName, String phoneNumber,
                                      String privacyLevel) {
        Account account = state.account(name);
        UpdateUserRequest request = new UpdateUserRequest();
        request.setId(account.id());
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(account.updatedEmail());
        request.setPhoneNumber(phoneNumber);
        request.setDefaultPrivacyLevel(privacyLevel);
        responses.status(api.clients().userApi().updateUserWithStatus(request));
    }

    @When("{string} updates their first name to {string} through the API")
    public void userUpdatesTheirFirstName(String name, String firstName) {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setId(state.account(name).id());
        request.setFirstName(firstName);
        responses.status(api.clients().userApi().updateUserWithStatus(request));
    }

    @When("a user with a numeric first name is created through the API")
    public void userWithNumericFirstNameIsCreated() {
        numericFirstNameRequest = new CreateUserRequest();
        JsonObject requestJson = JsonParser.parseString(new Gson().toJson(numericFirstNameRequest))
                .getAsJsonObject();
        requestJson.addProperty("firstName", 123);
        numericFirstNameResponse = api.clients().userApi().createUserWithRawJson(requestJson.toString());
        responses.status(numericFirstNameResponse.statusCode());
    }

    @When("{string} attempts to change their balance to {long} through the API")
    public void userAttemptsToChangeTheirBalance(String name, long newBalance) {
        responses.status(api.clients().userApi()
                .updateUserBalance(state.account(name).id(), newBalance));
    }

    @When("{string} reads user ID {string} through the API")
    public void userReadsUserId(String name, String userId) {
        state.account(name);
        userResponse = api.clients().userApi().getUserById(userId);
        responses.status(userResponse.statusCode());
    }

    @When("{string} reads user {string}'s account through the API")
    public void userReadsAnotherUsersAccount(String requesterName, String otherName) {
        state.account(requesterName);
        userResponse = api.clients().userApi().getUserById(state.account(otherName).id());
        responses.status(userResponse.statusCode());
    }

    @When("{string} reads their own account through the API")
    public void userReadsTheirOwnAccount(String name) {
        userResponse = api.clients().userApi().getUserById(state.account(name).id());
        responses.status(userResponse.statusCode());
    }

    @When("an anonymous client reads the public profile of {string}")
    public void anonymousClientReadsPublicProfile(String name) {
        publicProfileResponse = api.anonymousClients().userApi()
                .getPublicProfile(state.account(name).username());
        responses.status(publicProfileResponse.statusCode());
    }

    @When("{string} logs in through an isolated API session")
    public void userLogsInThroughIsolatedApiSession(String name) {
        Account account = state.account(name);
        LoginResponse loginResponse = api.logoutClients().loginApi()
                .login(account.username(), account.password());
        responses.loginResponse(loginResponse);
    }

    @When("the current isolated API session is checked")
    public void currentIsolatedApiSessionIsChecked() {
        isolatedAuthResponse = api.logoutClients().loginApi().checkAuth();
        responses.status(isolatedAuthResponse.statusCode());
    }

    @When("the current isolated API session logs out")
    public void currentIsolatedApiSessionLogsOut() {
        RawApiResponse logoutResponse = api.logoutClients().logoutApi().logoutWithStatus();
        responses.status(logoutResponse.statusCode());
    }

    @When("an anonymous client requests the users list")
    public void anonymousClientRequestsUsersList() {
        anonymousUsersResponse = api.anonymousClients().userApi().getUsers();
        responses.status(anonymousUsersResponse.getStatusCode());
    }

    @Then("the user is returned in the API response")
    public void userIsReturned() {
        assertThat(responses.createUserResponse().getUser()).as("Created account").isNotNull();
    }

    @Then("the users response contains no user records")
    public void usersResponseContainsNoUserRecords() {
        assertThat(anonymousUsersResponse.getResults() == null || anonymousUsersResponse.getResults().isEmpty())
                .as("An unauthenticated response must not contain user records")
                .isTrue();
    }

    @Then("the user validation response identifies firstName")
    public void userValidationResponseIdentifiesFirstName() {
        JsonArray errors = JsonParser.parseString(numericFirstNameResponse.body())
                .getAsJsonObject()
                .getAsJsonArray("errors");
        assertThat(errors).as("Validation errors").isNotNull();
        boolean identifiesFirstName = StreamSupport.stream(errors.spliterator(), false)
                .map(error -> error.getAsJsonObject())
                .anyMatch(error -> error.has("param")
                        && "firstName".equals(error.get("param").getAsString()));
        assertThat(identifiesFirstName)
                .as("Validation errors should identify firstName")
                .isTrue();
    }

    @Then("the rejected user is absent from both databases")
    public void rejectedUserIsAbsentFromBothDatabases() {
        database.db().awaitRowsInBoth(
                "users", "username", numericFirstNameRequest.getUsername(), 0);
    }

    @Then("the private user response contains the error {string}")
    public void privateUserResponseContainsError(String expectedError) {
        assertThat(userResponse.body())
                .as("Private profile access response body")
                .isEqualTo("{\"error\":\"" + expectedError + "\"}");
    }

    @Then("the API user response identifies {string}")
    public void apiUserResponseIdentifies(String name) {
        JsonObject user = userFromResponse(userResponse);
        Account account = state.account(name);
        assertThat(user.get("id").getAsString())
                .as("User ID returned by the API")
                .isEqualTo(account.id());
        assertThat(user.get("username").getAsString())
                .as("Username returned by the API")
                .isEqualTo(account.username());
    }

    @Then("the API user response for {string} has a balance of {long}")
    public void apiUserResponseHasBalance(String name, long balance) {
        JsonObject user = userFromResponse(userResponse);
        assertThat(user.get("id").getAsString())
                .as("User ID returned by the API")
                .isEqualTo(state.account(name).id());
        assertThat(user.get("balance").getAsLong())
                .as("User balance returned by the API")
                .isEqualTo(balance);
    }

    @Then("the API user response for {string} has first name {string}")
    public void apiUserResponseHasFirstName(String name, String firstName) {
        JsonObject user = userFromResponse(userResponse);
        assertThat(user.get("id").getAsString())
                .as("User ID returned by the API")
                .isEqualTo(state.account(name).id());
        assertThat(user.get("firstName").getAsString())
                .as("First name returned by the API")
                .isEqualTo(firstName);
    }

    @Then("the public profile contains only firstName, lastName and avatar")
    public void publicProfileContainsOnlyPublicUserFields() {
        JsonObject user = JsonParser.parseString(publicProfileResponse.body())
                .getAsJsonObject()
                .getAsJsonObject("user");
        Set<String> fields = user.keySet();
        assertThat(fields)
                .as("Public profile fields")
                .contains("firstName", "lastName")
                .allMatch(Set.of("firstName", "lastName", "avatar")::contains);
    }

    @Then("the isolated API session belongs to {string}")
    public void isolatedApiSessionBelongsTo(String name) {
        JsonObject user = JsonParser.parseString(isolatedAuthResponse.body())
                .getAsJsonObject()
                .getAsJsonObject("user");
        assertThat(user.get("id").getAsString())
                .as("Authenticated user ID in checkAuth response")
                .isEqualTo(state.account(name).id());
    }

    @Then("the login response contains the details of {string} with a zero balance and a hashed password")
    public void loginResponseContainsTheUserDetails(String name) {
        Account account = state.account(name);
        User user = responses.loginResponse().getUser();
        assertThat(user).as("User in the login response").isNotNull();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(user.getFirstName()).as("First name returned by login").isEqualTo(account.request().getFirstName());
        softly.assertThat(user.getLastName()).as("Last name returned by login").isEqualTo(account.request().getLastName());
        softly.assertThat(user.getEmail()).as("Email returned by login").isEqualTo(account.request().getEmail());
        softly.assertThat(user.getBalance()).as("New user's balance").isZero();
        softly.assertThat(user.getPassword()).as("Password returned by login").isNotEqualTo(account.password());
        softly.assertAll();
    }

    @Then("the API response contains the validation error {string} with these nested errors:")
    public void apiResponseContainsTheValidationError(String message, DataTable nestedErrors) {
        CreateUserResponse response = responses.createUserResponse();
        assertThat(response.getErrors()).as("Top-level validation errors").isNotNull().hasSize(1);

        JsonObject validationError = response.getErrors().get(0).getAsJsonObject();
        JsonArray nested = validationError.getAsJsonArray("nestedErrors");
        assertThat(nested).as("Nested validation errors for the invalid user fields").isNotNull();

        List<String> expectedDetails = nestedErrors.asMaps().stream()
                .map(row -> row.get("param") + "|" + row.get("msg") + "|" + row.get("location"))
                .toList();
        assertThat(nested).as("Nested validation errors for the invalid user fields").hasSize(expectedDetails.size());
        List<String> actualDetails = StreamSupport.stream(nested.spliterator(), false)
                .map(error -> error.getAsJsonObject())
                .map(error -> error.get("param").getAsString()
                        + "|" + error.get("msg").getAsString()
                        + "|" + error.get("location").getAsString())
                .toList();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(response.getUser()).as("User response for a rejected signup").isNull();
        softly.assertThat(validationError.get("param").getAsString()).as("Top-level validation error param")
                .isEqualTo("_error");
        softly.assertThat(validationError.get("msg").getAsString()).as("Top-level validation error message")
                .isEqualTo(message);
        softly.assertThat(actualDetails).as("Invalid user field params, messages, and locations")
                .containsExactlyInAnyOrderElementsOf(expectedDetails);
        softly.assertAll();
    }

    private void createUser(String name, CreateUserRequest request) {
        CreateUserResponse response = api.clients().userApi().createUser(request);
        responses.createUserResponse(response);
        if (response.getUser() != null) {
            state.addAccount(name, new Account(request, response.getUser().getId()));
        }
    }

    private static JsonObject userFromResponse(RawApiResponse response) {
        return JsonParser.parseString(response.body())
                .getAsJsonObject()
                .getAsJsonObject("user");
    }
}
