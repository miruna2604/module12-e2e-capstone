package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.ScenarioState;
import framework.api.model.request.CreateBankAccountRequest;
import framework.api.model.response.CreateBankAccountResponse;
import framework.api.model.response.DeleteBankAccountResponse;
import io.cucumber.java.en.When;

public class BankAccountApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;

    public BankAccountApiSteps(ApiContext api, ApiResponses responses, ScenarioState state) {
        this.api = api;
        this.responses = responses;
        this.state = state;
    }

    @When("{string} creates the bank account {string} with routing number {string} and account number {string} through the API")
    public void userCreatesBankAccount(String name, String bankName, String routingNumber, String accountNumber) {
        CreateBankAccountResponse response = api.clients().bankAccountApi().createBankAccount(
                new CreateBankAccountRequest(state.account(name).id(), bankName, accountNumber, routingNumber));
        responses.graphQlErrors(response.getErrors());
        if (response.getErrors() == null) {
            state.bankAccountId(response.getData().getCreateBankAccount().getId());
        }
    }

    @When("{string} deletes the bank account through the API")
    public void userDeletesBankAccount(String name) {
        DeleteBankAccountResponse response = api.clients().bankAccountApi().deleteBankAccount(state.bankAccountId());
        responses.graphQlErrors(response.getErrors());
    }

    @When("an anonymous client requests the bank accounts list")
    public void anonymousClientRequestsBankAccountsList() {
        responses.status(api.anonymousClients().bankAccountApi().getBankAccountsStatus());
    }
}
