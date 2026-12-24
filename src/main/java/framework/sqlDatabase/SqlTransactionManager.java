package framework.sqlDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages database transactions (commit/rollback)
 * Provides transaction control for multi-statement operations
 */
public class SqlTransactionManager {

  private static final Logger logger = Logger.getLogger(SqlTransactionManager.class.getName());
  private final SqlDbConnection connection;
  private boolean isTransactionActive = false;

  public SqlTransactionManager(SqlDbConnection connection) {
    this.connection = connection;
  }

  /**
   * Begin a new transaction
   */
  public void beginTransaction() throws SQLException {
    if (isTransactionActive) {
      throw new SQLException("Transaction already in progress");
    }

    Connection conn = connection.getConnection();
    conn.setAutoCommit(false);
    isTransactionActive = true;
    logger.info("Transaction started");
  }

  /**
   * Commit current transaction
   */
  public void commit() throws SQLException {
    if (!isTransactionActive) {
      throw new SQLException("No active transaction to commit");
    }

    try {
      Connection conn = connection.getConnection();
      conn.commit();
      conn.setAutoCommit(true);
      isTransactionActive = false;
      logger.info("Transaction committed");
    } catch (SQLException e) {
      logger.log(Level.SEVERE, "Error committing transaction", e);
      throw e;
    }
  }

  /**
   * Rollback current transaction
   */
  public void rollback() throws SQLException {
    if (!isTransactionActive) {
      throw new SQLException("No active transaction to rollback");
    }

    try {
      Connection conn = connection.getConnection();
      conn.rollback();
      conn.setAutoCommit(true);
      isTransactionActive = false;
      logger.info("Transaction rolled back");
    } catch (SQLException e) {
      logger.log(Level.SEVERE, "Error rolling back transaction", e);
      throw e;
    }
  }

  /**
   * Check if transaction is active
   */
  public boolean isTransactionActive() {
    return isTransactionActive;
  }

  /**
   * Execute a callback within a transaction
   * Automatically handles commit/rollback
   */
  public void executeInTransaction(TransactionCallback callback) throws SQLException {
    beginTransaction();
    try {
      callback.execute();
      commit();
    } catch (SQLException e) {
      rollback();
      throw e;
    }
  }

  /**
   * Callback interface for transaction operations
   */
  @FunctionalInterface
  public interface TransactionCallback {
    void execute() throws SQLException;
  }

  /**
   * Execute multiple operations within a single transaction
   */
  public <T> T executeInTransaction(TransactionFunction<T> function) throws SQLException {
    beginTransaction();
    try {
      T result = function.execute();
      commit();
      return result;
    } catch (SQLException e) {
      rollback();
      throw e;
    }
  }

  /**
   * Callback interface for transaction operations with return value
   */
  @FunctionalInterface
  public interface TransactionFunction<T> {
    T execute() throws SQLException;
  }
}
