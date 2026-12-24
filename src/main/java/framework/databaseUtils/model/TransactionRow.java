package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRow extends CommonRowFields {
    private String source;
    private Long amount;
    private String description;
    private String privacyLevel;
    private String receiverId;
    private String senderId;
    private Long balanceAtCompletion;
    private String status;
    private String requestStatus;
    private String requestResolvedAt;
}
