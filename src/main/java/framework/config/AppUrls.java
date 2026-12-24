package framework.config;

/** Resolves the URLs of the RWA frontend and backend, adding the scheme when the configuration omits it. */
public final class AppUrls {

    private AppUrls() {
    }

    public static String app() {
        return absolute(ConfigManager.get("base.url"));
    }

    public static String api() {
        return absolute(System.getenv().getOrDefault("API_BASE_URL", "http://localhost:3001"));
    }

    private static String absolute(String url) {
        return url.startsWith("http://") || url.startsWith("https://") ? url : "http://" + url;
    }
}
