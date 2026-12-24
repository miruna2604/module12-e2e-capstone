package framework.api.clients;

import framework.api.model.response.PublicTransactionResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

public class TransactionContactsApiClient {
    private static final String TRANSACTION_CONTACTS_PATH = "/transactions/contacts";

    private final RestClient restClient;
    private final Gson gson;

    public TransactionContactsApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public PublicTransactionResponse getTransactionContacts() {
        APIResponse response = restClient.get(TRANSACTION_CONTACTS_PATH);
        try {
            return gson.fromJson(response.text(), PublicTransactionResponse.class);
        } finally {
            response.dispose();
        }
    }
}
