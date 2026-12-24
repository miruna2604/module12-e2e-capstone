package context;

import framework.api.model.response.CreateTransactionResponse;
import framework.api.model.response.CreateUserResponse;
import framework.api.model.response.LikeResponse;
import framework.api.model.response.ListBankAccountResponse;
import framework.api.model.response.LoginResponse;

import java.util.ArrayList;
import java.util.List;

/** The responses of the API calls made in the running scenario. */
public class ApiResponses {

    private int status;
    private Object graphQlErrors;
    private LoginResponse loginResponse;
    private CreateUserResponse createUserResponse;
    private ListBankAccountResponse listBankAccountResponse;
    private String paymentDescription;
    private final List<CreateTransactionResponse> transactionResponses = new ArrayList<>();
    private final List<LikeResponse> likeResponses = new ArrayList<>();
    private final List<String> likedTransactionIds = new ArrayList<>();

    /** The HTTP status of the latest call. */
    public int status() {
        return status;
    }

    public void status(int status) {
        this.status = status;
    }

    /** The GraphQL errors of the latest call, or null when it succeeded. */
    public Object graphQlErrors() {
        return graphQlErrors;
    }

    public void graphQlErrors(Object graphQlErrors) {
        this.graphQlErrors = graphQlErrors;
    }

    public LoginResponse loginResponse() {
        return loginResponse;
    }

    public void loginResponse(LoginResponse loginResponse) {
        this.loginResponse = loginResponse;
        status(loginResponse.getStatusCode());
    }

    public CreateUserResponse createUserResponse() {
        return createUserResponse;
    }

    public void createUserResponse(CreateUserResponse createUserResponse) {
        this.createUserResponse = createUserResponse;
        status(createUserResponse.getStatusCode());
    }

    public ListBankAccountResponse listBankAccountResponse() {
        return listBankAccountResponse;
    }

    public void listBankAccountResponse(ListBankAccountResponse listBankAccountResponse) {
        this.listBankAccountResponse = listBankAccountResponse;
    }

    public String paymentDescription() {
        return paymentDescription;
    }

    public void paymentDescription(String paymentDescription) {
        this.paymentDescription = paymentDescription;
    }

    public List<CreateTransactionResponse> transactionResponses() {
        return transactionResponses;
    }

    public void addTransactionResponse(CreateTransactionResponse response) {
        transactionResponses.add(response);
        status(response.getStatusCode());
    }

    public List<LikeResponse> likeResponses() {
        return likeResponses;
    }

    public void addLikeResponse(LikeResponse response, String transactionId) {
        likeResponses.add(response);
        likedTransactionIds.add(transactionId);
        status(response.getStatusCode());
    }

    public List<String> transactionIds() {
        return transactionResponses.stream().map(response -> response.getTransaction().getId()).toList();
    }

    public List<String> likedTransactionIds() {
        return likedTransactionIds;
    }
}
