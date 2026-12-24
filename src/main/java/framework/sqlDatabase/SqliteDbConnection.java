package framework.sqlDatabase;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite database connection implementation with HikariCP connection pooling
 */
public class SqliteDbConnection implements SqlDbConnection {

  private static final Logger logger = Logger.getLogger(SqliteDbConnection.class.getName());
  private HikariDataSource dataSource;
  private boolean connected = false;

  public SqliteDbConnection() {
    initializeConnectionPool();
  }

  /**
   * Initialize HikariCP connection pool
   */
  private void initializeConnectionPool() {
    try {
      HikariConfig config = new HikariConfig();
      config.setJdbcUrl(SqliteConfig.getJdbcUrl());
      config.setMaximumPoolSize(SqliteConfig.getConnectionPoolSize());
      config.setConnectionTimeout(SqliteConfig.getConnectionTimeoutMs());
      config.setAutoCommit(true);
      config.setRegisterMbeans(true);

      this.dataSource = new HikariDataSource(config);
      logger.info("HikariCP Connection Pool initialized for SQLite");
    } catch (Exception e) {
      logger.log(Level.SEVERE, "Failed to initialize connection pool", e);
    }
  }

  @Override
  public void connect() throws SQLException {
    try (Connection conn = dataSource.getConnection()) {
      // Test connection
      if (conn.isValid(5)) {
        connected = true;
        logger.info("SQLite database connection established");
        // Enable foreign keys
        try (Statement stmt = conn.createStatement()) {
          stmt.execute("PRAGMA foreign_keys = ON");
        }
      }
    }
  }

  @Override
  public void close() throws SQLException {
    if (dataSource != null) {
      dataSource.close();
      connected = false;
      logger.info("SQLite database connection closed");
    }
  }

  @Override
  public boolean isConnected() {
    return connected && (dataSource != null && !dataSource.isClosed());
  }

  @Override
  public Connection getConnection() throws SQLException {
    if (dataSource == null || dataSource.isClosed()) {
      throw new SQLException("Connection pool not available");
    }
    return dataSource.getConnection();
  }

  @Override
  public String getConnectionInfo() {
    if (dataSource == null) {
      return "Not initialized";
    }
    return String.format(
        "SQLite Connection Pool [Active: %d, Total: %d]",
        dataSource.getHikariPoolMXBean().getActiveConnections(),
        dataSource.getHikariPoolMXBean().getTotalConnections());
  }

  @Override
  public List<Map<String, Object>> executeQuery(String sql, Object... params) throws SQLException {
    List<Map<String, Object>> results = new ArrayList<>();

    try (Connection conn = getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

      for (int i = 0; i < params.length; i++) {
        pstmt.setObject(i + 1, params[i]);
      }

      try (ResultSet rs = pstmt.executeQuery()) {
        ResultSetMetaData metadata = rs.getMetaData();
        int columnCount = metadata.getColumnCount();

        while (rs.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          for (int i = 1; i <= columnCount; i++) {
            row.put(metadata.getColumnName(i), rs.getObject(i));
          }
          results.add(row);
        }
      }
    }

    return results;
  }

  @Override
  public Map<String, Object> querySingleRow(String sql, Object... params) throws SQLException {
    List<Map<String, Object>> results = executeQuery(sql, params);
    return results.isEmpty() ? new HashMap<>() : results.get(0);
  }

  @Override
  public List<String> getTableNames() throws SQLException {
    List<String> tables = new ArrayList<>();
    String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'";

    try (Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        tables.add(rs.getString("name"));
      }
    }

    return tables;
  }

  @Override
  public boolean tableExists(String tableName) throws SQLException {
    String sql = "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name = ?";
    Map<String, Object> result = querySingleRow(sql, tableName);

    return ((Number) result.getOrDefault("COUNT(*)", 0)).intValue() > 0;
  }

  @Override
  public List<String> getColumnNames(String tableName) throws SQLException {
    List<String> columns = new ArrayList<>();
    String sql = "PRAGMA table_info(" + tableName + ")";

    try (Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        columns.add(rs.getString("name"));
      }
    }

    return columns;
  }

  @Override
  public long getTableRowCount(String tableName) throws SQLException {
    String sql = "SELECT COUNT(*) as count FROM " + tableName;
    Map<String, Object> result = querySingleRow(sql);

    return ((Number) result.getOrDefault("count", 0)).longValue();
  }
}
