package framework.databaseUtils.tables;

import framework.databaseUtils.connections.IDbConnection;

import java.util.List;
import java.util.Objects;

public abstract class AbstractTable<T> {
    private final IDbConnection connection;

    protected String getMainColumnName(){
        return "userId";
    }

    protected AbstractTable(IDbConnection connection) {
        this.connection = Objects.requireNonNull(connection, "connection must not be null");
    }

    protected final IDbConnection getConnection() {
        return connection;
    }

    public abstract boolean isRowPresent(String id);

    public abstract List<T> getRowsForId(String column, String id);

    public List<T> getRowsForId(String id){
        return getRowsForId(getMainColumnName(), id);
    }
}
