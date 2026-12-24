package steps.api;

import context.ApiContext;
import context.ApiResponses;
import context.ScenarioState;
import framework.api.model.request.CommentRequest;
import framework.api.model.request.LikeRequest;
import framework.api.model.response.RawApiResponse;
import framework.testdata.Account;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

/** Likes and comments on an existing transaction, and marking notifications as read. */
public class SocialApiSteps {

    private final ApiContext api;
    private final ApiResponses responses;
    private final ScenarioState state;
    private RawApiResponse likesResponse;
    private RawApiResponse commentsResponse;

    public SocialApiSteps(ApiContext api, ApiResponses responses, ScenarioState state) {
        this.api = api;
        this.responses = responses;
        this.state = state;
    }

    @When("{string} likes the transaction through the API")
    public void userLikesTheTransaction(String name) {
        responses.addLikeResponse(
                api.clients().likeApi().likeTransaction(LikeRequest.builder().transactionId(state.transactionId()).build()),
                state.transactionId());
    }

    @When("{string} comments {string} on the transaction through the API")
    public void userCommentsOnTheTransaction(String name, String comment) {
        responses.status(api.clients().commentApi()
                .addComment(new CommentRequest(state.transactionId(), comment)).getStatusCode());
    }

    @When("{string} marks the notification as read through the API")
    public void userMarksTheNotificationAsRead(String name) {
        responses.status(api.clients().notificationApi().markAsRead(state.notificationId()));
    }

    @When("the client retrieves likes for the transaction through the API")
    public void clientRetrievesLikesForTransaction() {
        likesResponse = api.clients().likeApi().getLikes(state.transactionId());
        responses.status(likesResponse.statusCode());
    }

    @Then("the likes response contains a like by {string} for this transaction")
    public void likesResponseContainsLikeBy(String name) {
        Account account = state.account(name);
        JsonArray likes = JsonParser.parseString(likesResponse.body())
                .getAsJsonObject()
                .getAsJsonArray("likes");
        boolean found = StreamSupport.stream(likes.spliterator(), false)
                .map(element -> element.getAsJsonObject())
                .anyMatch(like -> account.id().equals(like.get("userId").getAsString())
                        && state.transactionId().equals(like.get("transactionId").getAsString()));

        assertThat(found)
                .as("The GET likes response should contain the third-party like for this transaction")
                .isTrue();
    }

    @When("the client retrieves comments for the transaction through the API")
    public void clientRetrievesCommentsForTransaction() {
        commentsResponse = api.clients().commentApi().getComments(state.transactionId());
        responses.status(commentsResponse.statusCode());
    }

    @Then("the comments response contains {string} by {string} for this transaction")
    public void commentsResponseContainsCommentBy(String content, String name) {
        Account account = state.account(name);
        JsonArray comments = JsonParser.parseString(commentsResponse.body())
                .getAsJsonObject()
                .getAsJsonArray("comments");
        boolean found = StreamSupport.stream(comments.spliterator(), false)
                .map(element -> element.getAsJsonObject())
                .anyMatch(comment -> account.id().equals(comment.get("userId").getAsString())
                        && state.transactionId().equals(comment.get("transactionId").getAsString())
                        && content.equals(comment.get("content").getAsString()));

        assertThat(found)
                .as("The GET comments response should contain the third-party comment for this transaction")
                .isTrue();
    }
}
