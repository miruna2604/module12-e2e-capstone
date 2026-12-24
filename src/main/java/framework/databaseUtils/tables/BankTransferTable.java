package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.BankTransferRow;

import java.util.List;

public class BankTransferTable extends AbstractTable<BankTransferRow> {
    public BankTransferTable() {
        this(DatabaseConnectionUtils.createConnection());
    }


    public BankTransferTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<BankTransferRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("banktransfers", column, id, BankTransferRow.class);
    }
}
