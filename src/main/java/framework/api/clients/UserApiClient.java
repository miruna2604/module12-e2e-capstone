package framework.api.clients;

import framework.api.model.request.CreateUserRequest;
import framework.api.model.request.UpdateUserBalanceRequest;
import framework.api.model.request.UpdateUserRequest;
import framework.api.model.response.CreateUserResponse;
import framework.api.model.response.RawApiResponse;
import framework.api.model.response.UsersResponse;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class UserApiClient {
    private static final String USERS_COLLECTION_PATH = "/users";

    private final RestClient restClient;
    private final Gson gson;

    public UserApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public UsersResponse getUsers() {
        APIResponse response = restClient.get(USERS_COLLECTION_PATH);
        try {
            UsersResponse usersResponse = gson.fromJson(response.text(), UsersResponse.class);
            usersResponse.setStatusCode(response.status());
            return usersResponse;
        } finally {
            response.dispose();
        }
    }

    public CreateUserResponse createUser(CreateUserRequest request) {
        APIResponse response = restClient.post(USERS_COLLECTION_PATH, gson.toJson(request));
        try {
            CreateUserResponse createUserResponse = gson.fromJson(response.text(), CreateUserResponse.class);
            createUserResponse.setStatusCode(response.status());
            return createUserResponse;
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse createUserWithRawJson(String jsonBody) {
        APIResponse response = restClient.post(USERS_COLLECTION_PATH, jsonBody);
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse getUserById(String userId) {
        APIResponse response = restClient.get(
                USERS_COLLECTION_PATH + "/" + encodePathSegment(userId));
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse getPublicProfile(String username) {
        APIResponse response = restClient.get(
                USERS_COLLECTION_PATH + "/profile/" + encodePathSegment(username));
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }

    public JsonElement updateUser(UpdateUserRequest request) {
        APIResponse response = restClient.patch(
                USERS_COLLECTION_PATH + "/" + request.getId(),
                gson.toJson(request));
        try {
            return gson.fromJson(response.text(), JsonElement.class);
        } finally {
            response.dispose();
        }
    }

    public int updateUserWithStatus(UpdateUserRequest request) {
        APIResponse response = restClient.patch(
                USERS_COLLECTION_PATH + "/" + request.getId(),
                gson.toJson(request));
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }

    public int updateUserBalance(String userId, long balance) {
        UpdateUserBalanceRequest request = new UpdateUserBalanceRequest(balance);
        APIResponse response = restClient.patch(
                USERS_COLLECTION_PATH + "/" + userId,
                gson.toJson(request));
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }

    private static String encodePathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
