package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.LikeRow;

import java.util.List;

public class LikeTable extends AbstractTable<LikeRow> {
    public LikeTable() {
        this(DatabaseConnectionUtils.createConnection());
    }

    public LikeTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<LikeRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("likes", column, id, LikeRow.class);
    }
}
