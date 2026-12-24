package framework.api.clients;

import framework.api.model.request.CommentRequest;
import framework.api.model.response.CommentResponse;
import framework.api.model.response.RawApiResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

public class CommentApiClient {
    private static final String COMMENTS_PATH = "/comments/";

    private final RestClient restClient;
    private final Gson gson;

    public CommentApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public CommentResponse addComment(CommentRequest request) {
        APIResponse response = restClient.post(
                COMMENTS_PATH + request.getTransactionId(),
                gson.toJson(request)
        );
        try {
            CommentResponse commentResponse = new CommentResponse();
            commentResponse.setStatusCode(response.status());
            commentResponse.setMessage(response.text());
            return commentResponse;
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse getComments(String transactionId) {
        APIResponse response = restClient.get(COMMENTS_PATH + transactionId);
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }
}
