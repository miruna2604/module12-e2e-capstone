package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DatabaseTables {
    private List<UserRow> users;
    private List<ContactRow> contacts;
    private List<BankAccountRow> bankaccounts;
    private List<TransactionRow> transactions;
    private List<LikeRow> likes;
    private List<CommentRow> comments;
    private List<NotificationRow> notifications;
    private List<BankTransferRow> banktransfers;
}
