package ui.data;

public final class Module4TestData {

    private Module4TestData() {}

    public static final String RECIPIENT = "Darrel Ortiz";
    public static final String AMOUNT = "25";

    public static String uniqueNote(String prefix) {
        return prefix + " " + java.util.UUID.randomUUID();
    }
}