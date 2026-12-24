package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.ContactRow;

import java.util.List;

public class ContactsTable extends AbstractTable<ContactRow> {
    public ContactsTable() {
        this(DatabaseConnectionUtils.createConnection());
    }


    public ContactsTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<ContactRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("contacts", column, id, ContactRow.class);
    }
}
