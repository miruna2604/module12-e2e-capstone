package framework.databaseUtils.connections;

import java.util.List;
import java.util.Map;

public interface IDbConnection {
    <T> List<T> getRowsForId(String tableName, String column, String id, Class<T> rowType);

    /** Names of all tables (collections) in the database. */
    List<String> getTableNames();

    /**
     * All rows of a table as field/value maps. Values are String, Boolean, BigDecimal or null,
     * and fields absent from a row are not present in its map.
     */
    List<Map<String, Object>> getAllRows(String tableName);
}
