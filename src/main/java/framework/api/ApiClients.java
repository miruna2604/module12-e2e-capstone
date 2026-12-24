package framework.api;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import framework.api.clients.BankAccountApiClient;
import framework.api.clients.CommentApiClient;
import framework.api.clients.ContactApiClient;
import framework.api.clients.LikeApiClient;
import framework.api.clients.LoginApiClient;
import framework.api.clients.LogoutApiClient;
import framework.api.clients.NotificationApiClient;
import framework.api.clients.PublicTransactionApiClient;
import framework.api.clients.TransactionApiClient;
import framework.api.clients.TransactionContactsApiClient;
import framework.api.clients.UserApiClient;
import framework.apiConfigs.GraphQlClient;
import framework.apiConfigs.RestClient;
import framework.config.AppUrls;

import java.util.HashMap;
import java.util.Map;

/**
 * One API session against the RWA backend: a Playwright request context shared by all the API clients,
 * so a login made with one client is visible to the others.
 */
public class ApiClients implements AutoCloseable {

    private final Playwright playwright;
    private final APIRequestContext request;
    private final GraphQlClient graphQl;
    private final RestClient restClient;

    private final LoginApiClient loginApi;
    private final LogoutApiClient logoutApi;
    private final UserApiClient userApi;
    private final BankAccountApiClient bankAccountApi;
    private final ContactApiClient contactApi;
    private final TransactionApiClient transactionApi;
    private final PublicTransactionApiClient publicTransactionApi;
    private final TransactionContactsApiClient transactionContactsApi;
    private final LikeApiClient likeApi;
    private final CommentApiClient commentApi;
    private final NotificationApiClient notificationApi;

    public ApiClients() {
        this(true);
    }

    public ApiClients(boolean includeConfiguredSessionCookie) {
        this(includeConfiguredSessionCookie, null);
    }

    public ApiClients(boolean includeConfiguredSessionCookie, int maxRedirects) {
        this(includeConfiguredSessionCookie, Integer.valueOf(maxRedirects));
    }

    private ApiClients(boolean includeConfiguredSessionCookie, Integer maxRedirects) {
        playwright = Playwright.create();

        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        if (includeConfiguredSessionCookie) {
            String sessionCookie = System.getenv("SESSION_COOKIE");
            if (sessionCookie != null && !sessionCookie.isBlank()) {
                headers.put("Cookie", sessionCookie);
            }
        }

        APIRequest.NewContextOptions requestOptions = new APIRequest.NewContextOptions()
                .setBaseURL(AppUrls.api())
                .setExtraHTTPHeaders(headers);
        if (maxRedirects != null) {
            requestOptions.setMaxRedirects(maxRedirects);
        }
        request = playwright.request().newContext(requestOptions);

        graphQl = new GraphQlClient(request);
        restClient = new RestClient(request);
        loginApi = new LoginApiClient(restClient);
        logoutApi = new LogoutApiClient(restClient);
        userApi = new UserApiClient(restClient);
        bankAccountApi = new BankAccountApiClient(graphQl, restClient);
        contactApi = new ContactApiClient(restClient);
        transactionApi = new TransactionApiClient(restClient);
        publicTransactionApi = new PublicTransactionApiClient(restClient);
        transactionContactsApi = new TransactionContactsApiClient(restClient);
        likeApi = new LikeApiClient(restClient);
        commentApi = new CommentApiClient(restClient);
        notificationApi = new NotificationApiClient(restClient);
    }

    public LoginApiClient loginApi() {
        return loginApi;
    }

    public LogoutApiClient logoutApi() {
        return logoutApi;
    }

    public UserApiClient userApi() {
        return userApi;
    }

    public BankAccountApiClient bankAccountApi() {
        return bankAccountApi;
    }

    public ContactApiClient contactApi() {
        return contactApi;
    }

    public TransactionApiClient transactionApi() {
        return transactionApi;
    }

    public PublicTransactionApiClient publicTransactionApi() {
        return publicTransactionApi;
    }

    public TransactionContactsApiClient transactionContactsApi() {
        return transactionContactsApi;
    }

    public LikeApiClient likeApi() {
        return likeApi;
    }

    public CommentApiClient commentApi() {
        return commentApi;
    }

    public NotificationApiClient notificationApi() {
        return notificationApi;
    }

    @Override
    public void close() {
        try {
            request.dispose();
        } finally {
            playwright.close();
        }
    }
}
