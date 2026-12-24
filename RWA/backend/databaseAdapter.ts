/**
 * DatabaseAdapter
 * Routes database writes to the SQLite mirror of the JSON (lowdb) database.
 * The JSON write is done by the caller (synchronously); the SQLite write is queued and runs in the background.
 */

import { sqliteWriter } from "./sqliteWriter";

type DbRecord = Record<string, any>;

export interface DatabaseAdapter {
  create(collection: string, record: DbRecord): void;
  update(collection: string, record: DbRecord): void;
  delete(collection: string, recordId: string): void;
  /** Replace the SQLite content with the given JSON database state. */
  seed(data: object): void;
}

export const databaseAdapter: DatabaseAdapter = {
  create: (collection, record) => sqliteWriter.insert(collection, record),
  update: (collection, record) => sqliteWriter.update(collection, record),
  delete: (collection, recordId) => sqliteWriter.delete(collection, recordId),
  seed: (data) => sqliteWriter.seed(data),
};
