package framework.api.model.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DeleteBankAccountRequest {
    private String operationName = "DeleteBankAccount";
    private String query = "mutation DeleteBankAccount($id: ID!) { deleteBankAccount(id: $id) }";
    private Variables variables;

    public DeleteBankAccountRequest(String id) {
        this.variables = new Variables(id);
    }

    @Data
    @NoArgsConstructor
    public static class Variables {
        private String id;

        public Variables(String id) {
            this.id = id;
        }
    }
}
