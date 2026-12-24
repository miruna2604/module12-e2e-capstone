package framework.api.model.response;

import lombok.Data;

@Data
public class PublicTransactionComment {
    private String id;
    private String uuid;
    private String content;
    private String userId;
    private String transactionId;
    private String createdAt;
    private String modifiedAt;

}
