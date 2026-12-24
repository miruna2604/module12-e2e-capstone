package framework.testdata;

import framework.api.model.request.CreateUserRequest;

/** A user created through the API, together with the credentials generated for it. */
public record Account(CreateUserRequest request, String id) {

    public String username() {
        return request.getUsername();
    }

    public String password() {
        return request.getPassword();
    }

    public String firstName() {
        return request.getFirstName();
    }

    /** The email an API profile update gives this user; derived from the username so it stays unique. */
    public String updatedEmail() {
        return "updated-" + username() + "@example.com";
    }
}
