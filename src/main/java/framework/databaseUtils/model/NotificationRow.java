package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data 
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRow extends CommonRowFields {
    private String userId;
    private String transactionId;
    private Boolean isRead;
    private String status;
    private String likeId;
    private String commentId;
}
