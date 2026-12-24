package framework.api.clients;

import framework.api.model.request.ListBankAccountRequest;
import framework.api.model.request.CreateBankAccountRequest;
import framework.api.model.request.DeleteBankAccountRequest;
import framework.api.model.response.ListBankAccountResponse;
import framework.api.model.response.CreateBankAccountResponse;
import framework.api.model.response.DeleteBankAccountResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.GraphQlClient;
import framework.apiConfigs.RestClient;

public class BankAccountApiClient {
    private static final String BANK_ACCOUNTS_PATH = "/bankAccounts";

    private final GraphQlClient graphQlClient;
    private final RestClient restClient;
    private final Gson gson;

    public BankAccountApiClient(GraphQlClient graphQlClient, RestClient restClient) {
        this.graphQlClient = graphQlClient;
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public int getBankAccountsStatus() {
        APIResponse response = restClient.get(BANK_ACCOUNTS_PATH);
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }

    public ListBankAccountResponse listBankAccounts() {
        return listBankAccounts(new ListBankAccountRequest());
    }

    public ListBankAccountResponse listBankAccounts(ListBankAccountRequest request) {
        APIResponse response = graphQlClient.executeJson(gson.toJson(request));
        try {
            return gson.fromJson(response.text(), ListBankAccountResponse.class);
        } finally {
            response.dispose();
        }
    }

    public CreateBankAccountResponse createBankAccount(CreateBankAccountRequest request) {
        APIResponse response = graphQlClient.executeJson(gson.toJson(request));
        try {
            return gson.fromJson(response.text(), CreateBankAccountResponse.class);
        } finally {
            response.dispose();
        }
    }

    public DeleteBankAccountResponse deleteBankAccount(String id) {
        return deleteBankAccount(new DeleteBankAccountRequest(id));
    }

    public DeleteBankAccountResponse deleteBankAccount(DeleteBankAccountRequest request) {
        APIResponse response = graphQlClient.executeJson(gson.toJson(request));
        try {
            return gson.fromJson(response.text(), DeleteBankAccountResponse.class);
        } finally {
            response.dispose();
        }
    }
}
