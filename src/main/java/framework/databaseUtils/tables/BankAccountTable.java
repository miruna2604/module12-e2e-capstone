package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.BankAccountRow;

import java.util.List;

public class BankAccountTable extends AbstractTable<BankAccountRow> {
    public BankAccountTable() {
        this(DatabaseConnectionUtils.createConnection());
    }

    public BankAccountTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<BankAccountRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("bankaccounts", column, id, BankAccountRow.class);
    }
}
