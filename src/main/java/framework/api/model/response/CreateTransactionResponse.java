package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class CreateTransactionResponse {
    private transient int statusCode;
    private Transaction transaction;
    private List<TransactionValidationError> errors;

}
