package framework.apiConfigs;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

public class GraphQlClient {
    private final APIRequestContext request;

    public GraphQlClient(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse execute(String operationName, String query, Map<String, Object> variables) {
        Map<String, Object> body = Map.of(
                "operationName", operationName,
                "query", query,
                "variables", variables
        );

        return request.post(
                "/graphql",
                RequestOptions.create().setData(body)
        );
    }

    public APIResponse executeJson(String requestBody) {
        return request.post(
                "/graphql",
                RequestOptions.create().setData(requestBody)
        );
    }
}
