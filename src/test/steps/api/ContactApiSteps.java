package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.ScenarioState;
import framework.api.model.response.ContactResponse;
import io.cucumber.java.en.When;

public class ContactApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;

    public ContactApiSteps(ApiContext api, ApiResponses responses, ScenarioState state) {
        this.api = api;
        this.responses = responses;
        this.state = state;
    }

    @When("{string} adds {string} as a contact through the API")
    public void userAddsAContact(String ownerName, String contactName) {
        ContactResponse response = api.clients().contactApi().addContact(state.account(contactName).id());
        responses.status(response.getStatusCode());
        state.contactId(response.getContact().getId());
    }

    @When("{string} removes the contact through the API")
    public void userRemovesTheContact(String ownerName) {
        responses.status(api.clients().contactApi().removeContact(state.contactId()));
    }
}
