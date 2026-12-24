package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class ListBankAccountResponse {
    private BankAccountData data;
    private List<GraphQlError> errors;

}
