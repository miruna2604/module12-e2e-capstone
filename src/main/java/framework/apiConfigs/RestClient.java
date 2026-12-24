package framework.apiConfigs;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

public class RestClient {
    private final APIRequestContext request;

    public RestClient(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse get(String path) {
        return request.get(path);
    }

    public APIResponse get(String path, Map<String, Object> queryParams) {
        RequestOptions options = RequestOptions.create();
        queryParams.forEach((key, value) ->
                options.setQueryParam(key, String.valueOf(value))
        );
        return request.get(path, options);
    }

    public APIResponse post(String path, Object body) {
        return request.post(path, RequestOptions.create().setData(body));
    }

    public APIResponse post(String path) {
        return request.post(path);
    }

    public APIResponse put(String path, Object body) {
        return request.put(path, RequestOptions.create().setData(body));
    }

    public APIResponse patch(String path, Object body) {
        return request.patch(path, RequestOptions.create().setData(body));
    }

    public APIResponse delete(String path) {
        return request.delete(path);
    }
}
