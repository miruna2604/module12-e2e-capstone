package framework.databaseUtils;

import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.connections.JsonFileDbConnection;

import java.nio.file.Path;

public final class DatabaseConnectionUtils {
    private DatabaseConnectionUtils() {
    }

    public static IDbConnection createConnection() {
        String configuredPath = System.getProperty("rwa.database.path", "RWA/data/database.json");
        return new JsonFileDbConnection(Path.of(configuredPath));
    }
}
