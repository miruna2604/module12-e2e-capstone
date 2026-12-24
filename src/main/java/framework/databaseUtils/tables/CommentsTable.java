package framework.databaseUtils.tables;

import framework.databaseUtils.DatabaseConnectionUtils;
import framework.databaseUtils.connections.IDbConnection;
import framework.databaseUtils.model.CommentRow;

import java.util.List;

public class CommentsTable extends AbstractTable<CommentRow> {
    public CommentsTable() {
        this(DatabaseConnectionUtils.createConnection());
    }


    public CommentsTable(IDbConnection connection) {
        super(connection);
    }

    @Override
    public boolean isRowPresent(String id) {
        return !getRowsForId("id", id).isEmpty();
    }

    @Override
    public List<CommentRow> getRowsForId(String column, String id) {
        return getConnection().getRowsForId("comments", column, id, CommentRow.class);
    }
}
