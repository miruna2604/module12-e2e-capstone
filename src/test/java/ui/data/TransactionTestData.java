package ui.data;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

public class TransactionTestData {

    public static Stream<Arguments> transactionData(String testId) {

        var inputStream = Objects.requireNonNull(
                TransactionTestData.class.getResourceAsStream(
                        "/testdata/transactions.csv"),
                "transactions.csv not found");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8))) {
            return reader.lines()
                    .skip(1)
                    .map(line -> line.split(",", -1))
                    .filter(values -> values[0].trim().equals(testId))
                    .map(values -> Arguments.of(
                            values[1].trim(),
                            values[2].trim(),
                            values[3].trim()))
                    .toList()
                    .stream();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to read transaction test data", e);
        }
    }

    public static String[] getTransactionData(String testId) {
        return transactionData(testId)
                .map(arguments -> Arrays.copyOf(arguments.get(), arguments.get().length, String[].class))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No test data for ID: " + testId));
    }
}