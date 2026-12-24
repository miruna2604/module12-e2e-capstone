package framework.api.model.response;

import lombok.Data;

@Data
public class BankAccount {
    private String id;
    private String uuid;
    private String userId;
    private String bankName;
    private String accountNumber;
    private String routingNumber;
    private boolean isDeleted;
    private String createdAt;
    private String modifiedAt;

}
