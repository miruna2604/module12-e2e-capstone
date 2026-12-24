/**
 * Rebuilds backend/sqlite/sqldatabase.db from data/database.json (the JSON database).
 * Usage: npm run db:sqlite:build
 */
import fs from "fs";
import path from "path";
import { sqliteWriter } from "../backend/sqliteWriter";

const source = path.join(__dirname, "../data/database.json");
const state = JSON.parse(fs.readFileSync(source, "utf-8"));

sqliteWriter.seed(state);
sqliteWriter
  .whenIdle()
  .then(() => sqliteWriter.close())
  .then(() => console.log(`[SQLiteSync] SQLite database rebuilt from ${source}`));
