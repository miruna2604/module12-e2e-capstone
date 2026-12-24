package framework.api.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private String id;
    private String uuid;
    private long amount;
    private String description;
    private String receiverId;
    private String senderId;
    private String status;
    private String createdAt;
    private String modifiedAt;
}
