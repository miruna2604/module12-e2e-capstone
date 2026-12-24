package framework.api.model.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DeleteBankAccountResponse {
    private Payload data;
    private List<GraphQlError> errors;

    @Data
    @NoArgsConstructor
    public static class Payload {
        private boolean deleteBankAccount;
    }
}
