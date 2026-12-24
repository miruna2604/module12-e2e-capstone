package framework.api.model.request;

import lombok.Getter;

@Getter
public class ListBankAccountRequest {
    private String operationName = "ListBankAccount";
    private String query = "query ListBankAccount { listBankAccount { id uuid userId bankName accountNumber routingNumber isDeleted createdAt modifiedAt } }";

}
