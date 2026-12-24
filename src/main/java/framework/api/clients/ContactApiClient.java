package framework.api.clients;

import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.api.model.response.ContactResponse;
import framework.apiConfigs.RestClient;

import java.util.Map;

public class ContactApiClient {
    private static final String CONTACTS_PATH = "/contacts";

    private final RestClient restClient;
    private final Gson gson;

    public ContactApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    /** Adds a user to the contacts of the logged-in user. */
    public ContactResponse addContact(String contactUserId) {
        APIResponse response = restClient.post(CONTACTS_PATH, gson.toJson(Map.of("contactUserId", contactUserId)));
        try {
            ContactResponse contactResponse = gson.fromJson(response.text(), ContactResponse.class);
            contactResponse.setStatusCode(response.status());
            return contactResponse;
        } finally {
            response.dispose();
        }
    }

    /** Removes a contact of the logged-in user and returns the HTTP status. */
    public int removeContact(String contactId) {
        APIResponse response = restClient.delete(CONTACTS_PATH + "/" + contactId);
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }
}
