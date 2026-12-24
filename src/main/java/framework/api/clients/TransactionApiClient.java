package framework.api.clients;

import framework.api.model.response.PublicTransaction;
import framework.api.model.request.CreateTransactionRequest;
import framework.api.model.response.CreateTransactionResponse;
import com.google.gson.Gson;

import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

import java.util.Map;

public class TransactionApiClient {
    private static final String TRANSACTIONS_PATH = "/transactions";

    private final RestClient restClient;
    private final Gson gson;

    public TransactionApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public PublicTransaction getTransactions() {
        APIResponse response = restClient.get(TRANSACTIONS_PATH);
        try {
            PublicTransaction transactionsResponse = gson.fromJson(response.text(), PublicTransaction.class);
            transactionsResponse.setStatusCode(response.status());
            return transactionsResponse;
        } finally {
            response.dispose();
        }
    }

    public APIResponse getTransactionsByStatus(String status) {
        return restClient.get(TRANSACTIONS_PATH, Map.of("status", status));
    }

    public APIResponse getTransactionById(String transactionId) {
        return restClient.get(TRANSACTIONS_PATH + "/" + transactionId);
    }

    public APIResponse createTransactionWithRawJson(String requestBody) {
        return restClient.post(TRANSACTIONS_PATH, requestBody);
    }

    public APIResponse updateTransactionWithRawJson(String transactionId, String requestBody) {
        return restClient.patch(TRANSACTIONS_PATH + "/" + transactionId, requestBody);
    }

    public CreateTransactionResponse createTransaction(CreateTransactionRequest request) {
        APIResponse response = restClient.post(TRANSACTIONS_PATH, gson.toJson(request));
        try {
            CreateTransactionResponse transactionResponse = gson.fromJson(response.text(),
                    CreateTransactionResponse.class);
            transactionResponse.setStatusCode(response.status());
            return transactionResponse;
        } finally {
            response.dispose();
        }
    }

    /**
     * Accepts or rejects a request transaction as the receiver of the request and
     * returns the HTTP status.
     */
    public int updateRequestStatus(String transactionId, String requestStatus) {
        APIResponse response = restClient.patch(
                TRANSACTIONS_PATH + "/" + transactionId,
                gson.toJson(Map.of("requestStatus", requestStatus)));
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }

    public int getTransactionByIdStatus(String transactionId) {
        APIResponse response = restClient.get(TRANSACTIONS_PATH + "/" + transactionId);
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }
}
