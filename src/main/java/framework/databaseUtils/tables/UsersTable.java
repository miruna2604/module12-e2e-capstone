package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.UserRow;

import java.util.List;

public class UsersTable extends AbstractTable<UserRow> {
    public UsersTable() {
        this(DatabaseConnectionUtils.createConnection());
    }

    @Override
    protected String getMainColumnName() {
        return "username";
    }

    public UsersTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<UserRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("users", column, id, UserRow.class);
    }
}
