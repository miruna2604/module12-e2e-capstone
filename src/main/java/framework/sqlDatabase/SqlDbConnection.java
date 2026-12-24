package framework.sqlDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Interface for SQLite database connections
 * Defines contract for database connectivity and operations
 */
public interface SqlDbConnection {

  /**
   * Establish connection to database
   */
  void connect() throws SQLException;

  /**
   * Close database connection
   */
  void close() throws SQLException;

  /**
   * Check if connection is active
   */
  boolean isConnected();

  /**
   * Get raw JDBC connection
   */
  Connection getConnection() throws SQLException;

  /**
   * Get connection status and pool info
   */
  String getConnectionInfo();

  /**
   * Execute a SELECT query and return results as list of maps
   */
  List<Map<String, Object>> executeQuery(String sql, Object... params) throws SQLException;

  /**
   * Execute a single row SELECT query
   */
  Map<String, Object> querySingleRow(String sql, Object... params) throws SQLException;

  /**
   * Get table names from database
   */
  List<String> getTableNames() throws SQLException;

  /**
   * Check if table exists
   */
  boolean tableExists(String tableName) throws SQLException;

  /**
   * Get column names for a table
   */
  List<String> getColumnNames(String tableName) throws SQLException;

  /**
   * Get row count for a table
   */
  long getTableRowCount(String tableName) throws SQLException;
}
