package framework.sqlDatabase;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * SQL Query executor for database operations
 * Provides methods to execute SELECT queries and retrieve results
 */
public class SqlQueryExecutor {

  private final SqlDbConnection connection;

  public SqlQueryExecutor(SqlDbConnection connection) {
    this.connection = connection;
  }

  /**
   * Execute a SELECT query and return all results
   *
   * @param sql SQL query string
   * @param params Query parameters
   * @return List of result rows as maps
   */
  public List<Map<String, Object>> executeQuery(String sql, Object... params) throws SQLException {
    return connection.executeQuery(sql, params);
  }

  /**
   * Execute a SELECT query and return single result
   *
   * @param sql SQL query string
   * @param params Query parameters
   * @return Single result row as map, or empty map if no results
   */
  public Map<String, Object> querySingleRow(String sql, Object... params) throws SQLException {
    return connection.querySingleRow(sql, params);
  }

  /**
   * Query users table
   *
   * @param userId User ID to query
   * @return User record as map
   */
  public Map<String, Object> getUserById(String userId) throws SQLException {
    String sql = "SELECT * FROM users WHERE id = ?";
    return querySingleRow(sql, userId);
  }

  /**
   * Query transactions table
   *
   * @param transactionId Transaction ID to query
   * @return Transaction record as map
   */
  public Map<String, Object> getTransactionById(String transactionId) throws SQLException {
    String sql = "SELECT * FROM transactions WHERE id = ?";
    return querySingleRow(sql, transactionId);
  }

  /**
   * Query bank accounts for a user
   *
   * @param userId User ID to query
   * @return List of bank account records
   */
  public List<Map<String, Object>> getBankAccountsByUserId(String userId) throws SQLException {
    String sql = "SELECT * FROM bankaccounts WHERE userId = ? AND isDeleted != 1";
    return executeQuery(sql, userId);
  }

  /**
   * Query transactions for a user
   *
   * @param userId User ID to query
   * @return List of transaction records
   */
  public List<Map<String, Object>> getTransactionsByUserId(String userId) throws SQLException {
    String sql =
        "SELECT * FROM transactions WHERE senderId = ? OR receiverId = ? ORDER BY createdAt DESC";
    return executeQuery(sql, userId, userId);
  }

  /**
   * Query likes for a transaction
   *
   * @param transactionId Transaction ID to query
   * @return List of like records
   */
  public List<Map<String, Object>> getLikesByTransactionId(String transactionId)
      throws SQLException {
    String sql = "SELECT * FROM likes WHERE transactionId = ?";
    return executeQuery(sql, transactionId);
  }

  /**
   * Query comments for a transaction
   *
   * @param transactionId Transaction ID to query
   * @return List of comment records
   */
  public List<Map<String, Object>> getCommentsByTransactionId(String transactionId)
      throws SQLException {
    String sql = "SELECT * FROM comments WHERE transactionId = ? ORDER BY createdAt DESC";
    return executeQuery(sql, transactionId);
  }

  /**
   * Query notifications for a user
   *
   * @param userId User ID to query
   * @return List of notification records
   */
  public List<Map<String, Object>> getNotificationsByUserId(String userId) throws SQLException {
    String sql = "SELECT * FROM notifications WHERE userId = ? ORDER BY createdAt DESC";
    return executeQuery(sql, userId);
  }

  /**
   * Query a row of any table by its id
   *
   * @param tableName Table name to query
   * @param id Row id
   * @return Row as map, or empty map if the row does not exist
   */
  public Map<String, Object> getRowById(String tableName, String id) throws SQLException {
    return querySingleRow("SELECT * FROM " + tableName + " WHERE id = ?", id);
  }

  /**
   * Query the rows of any table where a column has the given value
   *
   * @param tableName Table name to query
   * @param column Column to filter on
   * @param value Value to match
   * @return List of rows ordered by id
   */
  public List<Map<String, Object>> getRowsByColumn(String tableName, String column, Object value)
      throws SQLException {
    return executeQuery(
        "SELECT * FROM " + tableName + " WHERE " + column + " = ? ORDER BY id", value);
  }

  /**
   * Count rows whose reference column points to a parent row that does not exist
   *
   * @return Number of orphaned rows
   */
  public long countOrphans(
      String childTable, String childColumn, String parentTable, String parentColumn)
      throws SQLException {
    String sql =
        String.format(
            "SELECT COUNT(*) AS count FROM %s WHERE %s IS NOT NULL AND %s NOT IN (SELECT %s FROM %s)",
            childTable, childColumn, childColumn, parentColumn, parentTable);
    return ((Number) querySingleRow(sql).getOrDefault("count", 0)).longValue();
  }

  /**
   * Query total count of records in a table
   *
   * @param tableName Table name to query
   * @return Row count
   */
  public long getTableRowCount(String tableName) throws SQLException {
    return connection.getTableRowCount(tableName);
  }

  /**
   * Verify foreign key relationship
   *
   * @param childTable Child table name
   * @param childColumn Child column name
   * @param parentTable Parent table name
   * @param parentColumn Parent column name
   * @param id Value to check
   * @return true if foreign key exists
   */
  public boolean verifyforeignKeyExists(
      String childTable,
      String childColumn,
      String parentTable,
      String parentColumn,
      String id)
      throws SQLException {
    String sql =
        String.format(
            "SELECT COUNT(*) as count FROM %s WHERE %s = ? AND %s IN (SELECT %s FROM %s)",
            childTable, childColumn, childColumn, parentColumn, parentTable);
    Map<String, Object> result = querySingleRow(sql, id);
    return ((Number) result.getOrDefault("count", 0)).intValue() > 0;
  }
}
