package context;

import framework.testdata.Account;

import java.util.HashMap;
import java.util.Map;

/** Data shared between the steps of one scenario: the named users and the records the scenario created. */
public class ScenarioState {

    private final Map<String, Account> accounts = new HashMap<>();
    private String transactionId;
    private String notificationId;
    private String bankAccountId;
    private String contactId;
    private String likeId;
    private String commentId;

    public void addAccount(String name, Account account) {
        accounts.put(name, account);
    }

    public Account account(String name) {
        Account account = accounts.get(name);
        if (account == null) {
            throw new IllegalStateException("No user named '" + name + "' was created in this scenario");
        }
        return account;
    }

    public String transactionId() {
        return required(transactionId, "transaction");
    }

    public void transactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String notificationId() {
        return required(notificationId, "notification");
    }

    public void notificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String bankAccountId() {
        return required(bankAccountId, "bank account");
    }

    public void bankAccountId(String bankAccountId) {
        this.bankAccountId = bankAccountId;
    }

    public String contactId() {
        return required(contactId, "contact");
    }

    public void contactId(String contactId) {
        this.contactId = contactId;
    }

    public String likeId() {
        return required(likeId, "like");
    }

    public void likeId(String likeId) {
        this.likeId = likeId;
    }

    public String commentId() {
        return required(commentId, "comment");
    }

    public void commentId(String commentId) {
        this.commentId = commentId;
    }

    private static String required(String id, String kind) {
        if (id == null) {
            throw new IllegalStateException("No " + kind + " was identified earlier in this scenario");
        }
        return id;
    }
}
