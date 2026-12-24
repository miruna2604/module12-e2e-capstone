package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.NotificationRow;

import java.util.List;

public class NotificationTable extends AbstractTable<NotificationRow> {
    public NotificationTable() {
        this(DatabaseConnectionUtils.createConnection());
    }

    public NotificationTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<NotificationRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("notifications", column, id, NotificationRow.class);
    }
}
