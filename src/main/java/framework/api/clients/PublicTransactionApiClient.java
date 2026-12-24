package framework.api.clients;

import framework.api.model.request.PublicTransactionRequest;
import framework.api.model.response.PublicTransactionResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

import java.util.HashMap;
import java.util.Map;

public class PublicTransactionApiClient {
    private static final String PUBLIC_TRANSACTIONS_PATH = "/transactions/public";

    private final RestClient restClient;
    private final Gson gson;

    public PublicTransactionApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public PublicTransactionResponse getPublicTransactions(PublicTransactionRequest request) {
        Map<String, Object> queryParams = new HashMap<>();
        if (request.getPage() != null) {
            queryParams.put("page", request.getPage());
        }
        if (request.getLimit() != null) {
            queryParams.put("limit", request.getLimit());
        }

        APIResponse response = queryParams.isEmpty()
                ? restClient.get(PUBLIC_TRANSACTIONS_PATH)
                : restClient.get(PUBLIC_TRANSACTIONS_PATH, queryParams);
        try {
            return gson.fromJson(response.text(), PublicTransactionResponse.class);
        } finally {
            response.dispose();
        }
    }
}
