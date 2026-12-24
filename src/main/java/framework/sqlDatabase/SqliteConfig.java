package framework.sqlDatabase;

import java.nio.file.Paths;

/**
 * SQLite configuration and properties management
 */
public class SqliteConfig {

  private static final String DB_NAME = "sqldatabase.db";
  private static final String DB_PATH = Paths.get("RWA", "backend", "sqlite").toString();
  private static final String JDBC_URL_PATTERN = "jdbc:sqlite:%s/%s";
  private static final int CONNECTION_POOL_SIZE = 5;
  private static final long CONNECTION_TIMEOUT_MS = 30000;

  public static String getJdbcUrl() {
    return String.format(JDBC_URL_PATTERN, DB_PATH, DB_NAME);
  }

  public static String getDatabasePath() {
    return Paths.get(DB_PATH, DB_NAME).toString();
  }

  public static int getConnectionPoolSize() {
    return CONNECTION_POOL_SIZE;
  }

  public static long getConnectionTimeoutMs() {
    return CONNECTION_TIMEOUT_MS;
  }

  public static String getDbName() {
    return DB_NAME;
  }

  public static String getDbPath() {
    return DB_PATH;
  }
}
