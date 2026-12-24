package framework.api.model.response;

import lombok.Data;

@Data
public class TransactionValidationError {
    private String value;
    private String msg;
    private String param;
    private String location;
}
