package framework.api.model.response;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Data
@NoArgsConstructor
public class CreateBankAccountResponse {
    private Data data;
    private List<GraphQlError> errors;

    @NoArgsConstructor
    public static class Data {
        @Getter
        @Setter
        private BankAccount createBankAccount;
    }
}
