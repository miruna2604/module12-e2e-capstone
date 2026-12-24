package framework.api.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateTransactionRequest {
    private String transactionType;
    private String amount;
    private String description;
    private String senderId;
    private String receiverId;
}
