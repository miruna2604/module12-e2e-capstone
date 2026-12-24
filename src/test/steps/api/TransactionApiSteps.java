package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.ScenarioState;
import framework.api.model.request.CreateTransactionRequest;
import framework.api.model.request.LikeRequest;
import framework.api.model.response.CreateTransactionResponse;
import framework.api.model.response.LikeResponse;
import framework.api.utils.ConversionUtils;
import framework.api.validations.apiResponse.CreateTransactionResponseValidation;
import framework.api.validations.apiResponse.LikeResponseValidation;
import framework.testdata.Account;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

public class TransactionApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;
    private String lastValidationResponseBody;

    public TransactionApiSteps(ApiContext api, ApiResponses responses, ScenarioState state) {
        this.api = api;
        this.responses = responses;
        this.state = state;
    }

    /**
     * Prepares a transaction to react to; the payment itself is not what the
     * scenario verifies.
     */
    @Given("a payment of {int} from {string} to {string} was made through the API")
    public void paymentWasMadeThroughTheApi(int amount, String senderName, String receiverName) {
        state.transactionId(api.accounts().pay(
                state.account(senderName), state.account(receiverName), String.valueOf(amount),
                "Payment through the API"));
    }

    @When("{string} pays {string} {int} through the API with the description {string}")
    public void userPaysUser(String senderName, String receiverName, int amount, String description) {
        createTransaction("payment", state.account(senderName), state.account(receiverName),
                String.valueOf(amount), description);
    }

    @When("{string} makes {int} payments of {int} cents to {string} through the API")
    public void userMakesPayments(String senderName, int numberOfPayments, int cents, String receiverName) {
        Account sender = state.account(senderName);
        Account receiver = state.account(receiverName);
        for (int i = 0; i < numberOfPayments; i++) {
            createTransaction("payment", sender, receiver, ConversionUtils.obtainUnitsAmountAsString(cents),
                    "API transaction " + sender.username());
        }
    }

    @When("{string} likes {int} of the payments through the API")
    public void userLikesPayments(String name, int numberOfLikes) {
        List<String> transactionIds = responses.transactionIds();
        for (String transactionId : transactionIds.subList(0, numberOfLikes)) {
            LikeResponse likeResponse = api.clients().likeApi()
                    .likeTransaction(LikeRequest.builder().transactionId(transactionId).build());
            responses.addLikeResponse(likeResponse, transactionId);
        }
    }

    @When("{string} requests {int} from {string} through the API with the description {string}")
    public void userRequestsMoney(String requesterName, int amount, String payerName, String description) {
        createTransaction("request", state.account(requesterName), state.account(payerName),
                String.valueOf(amount), description);
    }

    @When("{string} accepts the request through the API")
    public void userAcceptsTheRequest(String name) {
        responses.status(api.clients().transactionApi().updateRequestStatus(state.transactionId(), "accepted"));
    }

    @When("an anonymous client requests the transactions list")
    public void anonymousClientRequestsTransactionsList() {
        responses.status(api.anonymousClients().transactionApi().getTransactions().getStatusCode());
    }

    @Then("the created transaction is a payment of {int} cents from {string} to {string} with the description {string}")
    public void createdTransactionIsValid(int cents, String senderName, String receiverName, String description) {
        CreateTransactionResponseValidation.validateResponse(
                lastTransactionResponse(), cents, description,
                state.account(senderName).id(), state.account(receiverName).id());
    }

    @Then("the payment and like responses are valid for payments of {int} cents from {string} to {string}")
    public void paymentAndLikeResponsesAreValid(int cents, String senderName, String receiverName) {
        for (CreateTransactionResponse response : responses.transactionResponses()) {
            CreateTransactionResponseValidation.validateResponse(
                    response, cents, responses.paymentDescription(),
                    state.account(senderName).id(), state.account(receiverName).id());
        }
        responses.likeResponses().forEach(LikeResponseValidation::validateResponse);
    }

    @When("the logged-in user reads the transaction through the API")
    public void loggedInUserReadsTransactionThroughTheApi() {
        responses.status(api.clients().transactionApi()
                .getTransactionByIdStatus(state.transactionId()));
    }

    @When("{string} submits an invalid transaction field {string} to {string} through the API")
    public void submitsInvalidTransactionField(String senderName, String field, String receiverName) {
        CreateTransactionRequest request = new CreateTransactionRequest(
                "payment",
                "23",
                "Invalid transaction payload",
                state.account(senderName).id(),
                state.account(receiverName).id());

        JsonObject requestJson = new Gson().toJsonTree(request).getAsJsonObject();
        switch (field) {
            case "transactionType" -> requestJson.addProperty(field, "unsupported");
            case "amount" -> requestJson.addProperty(field, "not-a-number");
            case "receiverId" -> requestJson.remove(field);
            default -> throw new IllegalArgumentException("Unsupported invalid field: " + field);
        }

        APIResponse response = api.clients().transactionApi()
                .createTransactionWithRawJson(requestJson.toString());
        try {
            responses.status(response.status());
            lastValidationResponseBody = response.text();
        } finally {
            response.dispose();
        }
    }

    @Then("the transaction validation error identifies {string}")
    public void transactionValidationErrorIdentifies(String field) {
        JsonArray errors = JsonParser.parseString(lastValidationResponseBody)
                .getAsJsonObject()
                .getAsJsonArray("errors");

        boolean fieldWasReported = false;
        for (JsonElement error : errors) {
            if (field.equals(error.getAsJsonObject().get("param").getAsString())) {
                fieldWasReported = true;
                break;
            }
        }
        assertThat(fieldWasReported).isTrue();
    }

    @When("the transaction list is filtered by status {string} through the API")
    public void filterTransactionsByStatus(String status) {
        APIResponse response = api.clients().transactionApi().getTransactionsByStatus(status);
        try {
            responses.status(response.status());
            lastValidationResponseBody = response.text();
        } finally {
            response.dispose();
        }
    }

    @Then("the filtered transaction list contains the expected {string} transaction")
    public void filteredListContainsExpectedTransaction(String status) {
        JsonArray results = JsonParser.parseString(lastValidationResponseBody)
                .getAsJsonObject()
                .getAsJsonArray("results");

        String expectedId = responses.transactionResponses().stream()
                .map(CreateTransactionResponse::getTransaction)
                .filter(transaction -> status.equals(transaction.getStatus()))
                .map(transaction -> transaction.getId())
                .findFirst()
                .orElseThrow(() -> new AssertionError("No test transaction has status " + status));

        boolean expectedTransactionFound = false;
        for (JsonElement result : results) {
            JsonObject transaction = result.getAsJsonObject();
            assertThat(transaction.get("status").getAsString()).isEqualTo(status);
            if (expectedId.equals(transaction.get("id").getAsString())) {
                expectedTransactionFound = true;
            }
        }

        assertThat(expectedTransactionFound).isTrue();
    }

    @When("{string} tries to set request status {string} through the API")
    public void triesToSetInvalidRequestStatus(String name, String requestStatus) {
        JsonObject body = new JsonObject();
        body.addProperty("requestStatus", requestStatus);

        APIResponse response = api.clients().transactionApi()
                .updateTransactionWithRawJson(state.transactionId(), body.toString());
        try {
            responses.status(response.status());
            lastValidationResponseBody = response.text();
        } finally {
            response.dispose();
        }
    }

    private void createTransaction(String type, Account sender, Account receiver, String amountInUnits,
            String description) {
        CreateTransactionResponse response = api.clients().transactionApi().createTransaction(
                new CreateTransactionRequest(type, amountInUnits, description, sender.id(), receiver.id()));
        responses.addTransactionResponse(response);
        responses.paymentDescription(description);
        if (response.getTransaction() != null) {
            state.transactionId(response.getTransaction().getId());
        }
    }

    private CreateTransactionResponse lastTransactionResponse() {
        List<CreateTransactionResponse> transactionResponses = responses.transactionResponses();
        return transactionResponses.get(transactionResponses.size() - 1);
    }
}
