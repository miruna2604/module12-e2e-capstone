/**
 * SqliteWriter
 * Mirrors every write made to the JSON (lowdb) database into SQLite.
 *
 * - The SQLite schema lives in ./sqlite/schema.sql and has the same tables and fields as the JSON file.
 * - Writes are executed strictly in the order they were requested (single promise queue), so parent rows
 *   always exist before the rows that reference them.
 * - Errors are logged with the [SQLiteSync] prefix and never reach the caller.
 *
 * Set SQLITE_SYNC=off to disable the mirror. It is also disabled automatically under Vitest.
 * Set SQLITE_DB_PATH to use a different database file.
 */

import fs from "fs";
import path from "path";

type SqliteCallback = (error: Error | null) => void;
type SqliteAllCallback = (error: Error | null, rows?: unknown[]) => void;

type SqliteDatabase = {
  close(callback: SqliteCallback): void;
  run(sql: string, params: unknown[], callback: SqliteCallback): void;
  all(sql: string, callback: SqliteAllCallback): void;
  exec(sql: string, callback: SqliteCallback): void;
};

type SqliteModule = {
  Database: new (filename: string, callback: SqliteCallback) => SqliteDatabase;
};

let sqlite3: SqliteModule | null = null;
try {
  sqlite3 = require("sqlite3") as SqliteModule;
} catch {
  sqlite3 = null;
}

const SCHEMA_VERSION = 2;
const SCHEMA_FILE = path.join(__dirname, "sqlite", "schema.sql");
const DEFAULT_DB_FILE = path.join(__dirname, "sqlite", "sqldatabase.db");

// Parents first. Matches the order of the CREATE TABLE statements in schema.sql.
export const SQLITE_TABLES = [
  "users",
  "bankaccounts",
  "contacts",
  "transactions",
  "likes",
  "comments",
  "notifications",
  "banktransfers",
];

type Row = Record<string, unknown>;

const isSyncDisabled = () => process.env.SQLITE_SYNC === "off" || !!process.env.VITEST;

class SqliteWriter {
  private db: SqliteDatabase | null = null;
  private columns: Record<string, string[]> = {};
  private queue: Promise<void> = Promise.resolve();

  // Public API (each call is queued and returns immediately)

  insert(collection: string, record: Row): void {
    const snapshot = this.toPlain(record) as Row;
    this.enqueue(`insert into ${collection}`, () =>
      this.upsert(this.tableOf(collection), snapshot)
    );
  }

  update(collection: string, record: Row): void {
    const snapshot = this.toPlain(record) as Row;
    this.enqueue(`update ${collection}`, () => this.upsert(this.tableOf(collection), snapshot));
  }

  delete(collection: string, recordId: string): void {
    this.enqueue(`delete from ${collection}`, async () => {
      await this.run(`DELETE FROM ${this.tableOf(collection)} WHERE id = ?`, [recordId]);
    });
  }

  /** Replace the whole SQLite content with the given JSON database state. */
  seed(data: object): void {
    const snapshot = this.toPlain(data) as Record<string, Row[]>;
    const byTable = Object.fromEntries(
      Object.entries(snapshot).map(([name, rows]) => [name.toLowerCase(), rows])
    );

    this.enqueue("seed", async () => {
      // Foreign keys are disabled while copying so the SQLite content always mirrors the JSON state,
      // including any dangling reference that may exist in it. The pragma cannot change inside a transaction.
      await this.run("PRAGMA foreign_keys = OFF");
      try {
        await this.run("BEGIN");
        try {
          for (const table of [...SQLITE_TABLES].reverse()) {
            await this.run(`DELETE FROM ${table}`);
          }
          for (const table of SQLITE_TABLES) {
            for (const row of byTable[table] ?? []) {
              await this.upsert(table, row);
            }
          }
          await this.run("COMMIT");
        } catch (error) {
          await this.run("ROLLBACK").catch(() => undefined);
          throw error;
        }
      } finally {
        await this.run("PRAGMA foreign_keys = ON");
      }
    });
  }

  /** Resolves when every queued write has been executed. */
  whenIdle(): Promise<void> {
    return this.queue;
  }

  close(): Promise<void> {
    this.queue = this.queue
      .then(async () => {
        const db = this.db;
        this.db = null;
        if (db) {
          await new Promise<void>((resolve, reject) =>
            db.close((error) => (error ? reject(error) : resolve()))
          );
        }
      })
      .catch((error) => console.error("[SQLiteSync] Failed to close the database:", error));
    return this.queue;
  }

  // Internals

  private enqueue(description: string, task: () => Promise<void>): void {
    if (isSyncDisabled()) {
      return;
    }
    this.queue = this.queue
      .then(async () => {
        await this.open();
        await task();
      })
      .catch((error) => console.error(`[SQLiteSync] Failed to ${description}:`, error));
  }

  private async open(): Promise<void> {
    if (this.db) {
      return;
    }
    if (!sqlite3) {
      throw new Error('Package "sqlite3" is not installed. Run "yarn add sqlite3"');
    }
    const file = process.env.SQLITE_DB_PATH || DEFAULT_DB_FILE;
    fs.mkdirSync(path.dirname(file), { recursive: true });

    this.db = await new Promise<SqliteDatabase>((resolve, reject) => {
      const connection = new sqlite3.Database(file, (error) =>
        error ? reject(error) : resolve(connection)
      );
    });

    await this.run("PRAGMA busy_timeout = 5000");
    await this.run("PRAGMA foreign_keys = ON");
    await this.ensureSchema();
    console.log(`[SQLiteSync] Connected to ${file}`);
  }

  private async ensureSchema(): Promise<void> {
    const [{ user_version: currentVersion }] = await this.all("PRAGMA user_version");
    if (currentVersion !== SCHEMA_VERSION) {
      // Outdated or brand new database: rebuild it from schema.sql (the app reseeds it right after).
      await this.run("PRAGMA foreign_keys = OFF");
      for (const table of [...SQLITE_TABLES].reverse()) {
        await this.run(`DROP TABLE IF EXISTS ${table}`);
      }
      await this.run("PRAGMA foreign_keys = ON");
    }
    await this.exec(fs.readFileSync(SCHEMA_FILE, "utf-8"));
    await this.run(`PRAGMA user_version = ${SCHEMA_VERSION}`);

    for (const table of SQLITE_TABLES) {
      const info = await this.all(`PRAGMA table_info(${table})`);
      this.columns[table] = info.map((column) => String(column.name));
    }
  }

  private async upsert(table: string, record: Row): Promise<void> {
    const columns = this.columns[table];
    if (!columns || !record.id) {
      throw new Error(`Cannot write to "${table}": unknown table or record without id`);
    }

    const unknown = Object.keys(record).filter((key) => !columns.includes(key));
    if (unknown.length) {
      console.warn(
        `[SQLiteSync] Ignoring fields not present in table ${table}: ${unknown.join(", ")}`
      );
    }

    const present = columns.filter((column) => column in record);
    const values = present.map((column) => this.toSqlValue(record[column]));
    const assignments = present
      .filter((column) => column !== "id")
      .map((column) => `${column} = excluded.${column}`)
      .join(", ");

    await this.run(
      `INSERT INTO ${table} (${present.join(", ")}) VALUES (${present.map(() => "?").join(", ")}) ` +
        `ON CONFLICT(id) DO UPDATE SET ${assignments}`,
      values
    );
  }

  /** Same representation lowdb writes to disk (Date -> ISO string, undefined fields dropped). */
  private toPlain(value: unknown): unknown {
    return JSON.parse(JSON.stringify(value));
  }

  private toSqlValue(value: unknown): unknown {
    if (typeof value === "boolean") {
      return value ? 1 : 0;
    }
    if (value !== null && typeof value === "object") {
      return JSON.stringify(value);
    }
    return value ?? null;
  }

  private tableOf(collection: string): string {
    const table = collection.toLowerCase();
    if (!SQLITE_TABLES.includes(table)) {
      throw new Error(`Unknown collection "${collection}"`);
    }
    return table;
  }

  private run(sql: string, params: unknown[] = []): Promise<void> {
    return new Promise((resolve, reject) =>
      this.db!.run(sql, params, (error: Error | null) => (error ? reject(error) : resolve()))
    );
  }

  private all(sql: string): Promise<Row[]> {
    return new Promise((resolve, reject) =>
      this.db!.all(sql, (error: Error | null, rows?: unknown[]) =>
        error ? reject(error) : resolve((rows ?? []) as Row[])
      )
    );
  }

  private exec(sql: string): Promise<void> {
    return new Promise((resolve, reject) =>
      this.db!.exec(sql, (error: Error | null) => (error ? reject(error) : resolve()))
    );
  }
}

export const sqliteWriter = new SqliteWriter();
