package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BankTransferRow extends CommonRowFields {
    private String userId;
    private String source;
    private Long amount;
    private String type;
    private String transactionId;
}
