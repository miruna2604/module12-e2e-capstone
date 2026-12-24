package context;

import framework.sqlDatabase.support.DualDatabase;

/** The JSON and SQLite databases of the running scenario. They open on first use and are closed by the scenario hooks. */
public class DatabaseContext {

    private DualDatabase db;

    public DualDatabase db() {
        if (db == null) {
            db = new DualDatabase();
        }
        return db;
    }

    public void close() {
        if (db != null) {
            db.close();
            db = null;
        }
    }
}
