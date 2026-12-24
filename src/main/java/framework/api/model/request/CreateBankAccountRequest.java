package framework.api.model.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateBankAccountRequest {
    private String operationName = "CreateBankAccount";
    private String query = "mutation CreateBankAccount($bankName: String!, $accountNumber: String!, $routingNumber: String!) { createBankAccount(bankName: $bankName, accountNumber: $accountNumber, routingNumber: $routingNumber) { id uuid userId bankName accountNumber routingNumber isDeleted createdAt } }";
    private Variables variables;

    public CreateBankAccountRequest(String userId, String bankName, String accountNumber, String routingNumber) {
        this.variables = new Variables(userId, bankName, accountNumber, routingNumber);
    }

    @Data
    @NoArgsConstructor
    public static class Variables {
        private String userId;
        private String bankName;
        private String accountNumber;
        private String routingNumber;

        public Variables(String userId, String bankName, String accountNumber, String routingNumber) {
            this.userId = userId;
            this.bankName = bankName;
            this.accountNumber = accountNumber;
            this.routingNumber = routingNumber;
        }
    }
}
