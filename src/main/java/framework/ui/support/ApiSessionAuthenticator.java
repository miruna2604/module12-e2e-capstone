package framework.ui.support;

import framework.api.model.response.LoginResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import framework.apiConfigs.HttpStatus;
import framework.config.AppUrls;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Authenticates a browser with the session created by an API login, so the UI can skip the sign-in form. */
public final class ApiSessionAuthenticator {

    private static final String SESSION_COOKIE = "connect.sid";

    private ApiSessionAuthenticator() {
    }

    public static void authenticate(BrowserContext context, Page page, LoginResponse loginResponse) {
        String appUrl = AppUrls.app();
        Cookie sessionCookie = toBrowserCookie(loginResponse.getConnectSidCookie(), appUrl);
        context.addCookies(List.of(sessionCookie));

        assertThat(context.cookies(appUrl))
                .as("%s must be present in the browser cookie store for %s", SESSION_COOKIE, appUrl)
                .anyMatch(cookie -> cookie.name.equals(SESSION_COOKIE) && cookie.value.equals(sessionCookie.value));

        String authState = new Gson().toJson(Map.of(
                "value", "authorized",
                "context", Map.of("user", loginResponse.getUser()),
                "_event", Map.of(
                        "name", "xstate.init",
                        "data", Map.of("type", "xstate.init"))));
        page.addInitScript("localStorage.setItem('authState', " + new Gson().toJson(authState) + ");");
        page.navigate(appUrl + "/user/settings");

        Number checkAuthStatus = (Number) page.evaluate("async apiUrl => {"
                + "const response = await fetch(apiUrl + '/checkAuth', { credentials: 'include' });"
                + "return response.status;"
                + "}", AppUrls.api());
        assertThat(checkAuthStatus.intValue())
                .as("The browser session cookie should authenticate /checkAuth")
                .isEqualTo(HttpStatus.OK.getCode());
    }

    private static Cookie toBrowserCookie(String setCookieHeader, String appUrl) {
        String cookiePair = Arrays.stream(setCookieHeader.split(";"))
                .map(String::trim)
                .filter(part -> part.startsWith(SESSION_COOKIE + "="))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Login Set-Cookie header did not contain " + SESSION_COOKIE));

        String cookieValue = cookiePair.substring(cookiePair.indexOf('=') + 1);
        assertThat(cookieValue).as("Session cookie value").isNotBlank();
        return new Cookie(SESSION_COOKIE, cookieValue).setUrl(appUrl);
    }
}
