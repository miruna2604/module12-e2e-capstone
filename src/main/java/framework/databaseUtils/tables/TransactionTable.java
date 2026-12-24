package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.TransactionRow;

import java.util.List;

public class TransactionTable extends AbstractTable<TransactionRow> {
    public TransactionTable() {
        this(DatabaseConnectionUtils.createConnection());
    }

    @Override
    protected String getMainColumnName() {
        return "senderId";
    }

    public TransactionTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<TransactionRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("transactions", column, id, TransactionRow.class);
    }

}
