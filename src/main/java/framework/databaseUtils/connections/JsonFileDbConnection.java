package framework.databaseUtils.connections;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class JsonFileDbConnection implements IDbConnection {
    private static final int READ_ATTEMPTS = 10;
    private static final long READ_RETRY_MILLIS = 50;
    private final Path databasePath;
    private final Gson gson;

    public JsonFileDbConnection(Path databasePath) {
        this.databasePath = Objects.requireNonNull(databasePath, "databasePath must not be null");
        this.gson = new Gson();
    }

    @Override
    public <T> List<T> getRowsForId(String tableName, String column, String id, Class<T> rowType) {
        Objects.requireNonNull(tableName, "tableName must not be null");
        Objects.requireNonNull(column, "column must not be null");
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(rowType, "rowType must not be null");
        if (column.isBlank()) {
            throw new IllegalArgumentException("column must not be blank");
        }

        JsonObject database = readDatabase();
        JsonElement tableElement = database.get(tableName);
        if (tableElement == null || !tableElement.isJsonArray()) {
            throw new IllegalArgumentException("No JSON table named '" + tableName + "'");
        }

        JsonArray rows = tableElement.getAsJsonArray();
        List<T> matchingRows = new ArrayList<>();
        for (JsonElement rowElement : rows) {
            if (!rowElement.isJsonObject()) {
                continue;
            }

            JsonObject row = rowElement.getAsJsonObject();
            JsonElement columnValue = row.get(column);
            if (columnValue != null && !columnValue.isJsonNull()
                    && id.equals(columnValue.getAsString())) {
                matchingRows.add(gson.fromJson(row, rowType));
            }
        }
        return matchingRows;
    }

    @Override
    public List<String> getTableNames() {
        return new ArrayList<>(readDatabase().keySet());
    }

    @Override
    public List<Map<String, Object>> getAllRows(String tableName) {
        Objects.requireNonNull(tableName, "tableName must not be null");
        JsonElement tableElement = readDatabase().get(tableName);
        if (tableElement == null || !tableElement.isJsonArray()) {
            throw new IllegalArgumentException("No JSON table named '" + tableName + "'");
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (JsonElement rowElement : tableElement.getAsJsonArray()) {
            if (!rowElement.isJsonObject()) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> field : rowElement.getAsJsonObject().entrySet()) {
                row.put(field.getKey(), toJavaValue(field.getValue()));
            }
            rows.add(row);
        }
        return rows;
    }

    private static Object toJavaValue(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
            if (primitive.isNumber()) {
                return primitive.getAsBigDecimal();
            }
            return primitive.getAsString();
        }
        return element.toString();
    }

    /** The backend rewrites the file in place, so a read can catch it half written: retry briefly. */
    private JsonObject readDatabase() {
        RuntimeException lastFailure = null;
        for (int attempt = 0; attempt < READ_ATTEMPTS; attempt++) {
            try {
                return JsonParser.parseString(Files.readString(databasePath)).getAsJsonObject();
            } catch (IOException | RuntimeException e) {
                lastFailure = new IllegalStateException("Could not read database JSON at " + databasePath, e);
                try {
                    Thread.sleep(READ_RETRY_MILLIS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        throw lastFailure;
    }
}
