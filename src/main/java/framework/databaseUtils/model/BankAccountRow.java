package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data 
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BankAccountRow extends CommonRowFields{

    private String userId;
    private String bankName;
    private String accountNumber;
    private String routingNumber;
    private Boolean isDeleted;

}
