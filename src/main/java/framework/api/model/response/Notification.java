package framework.api.model.response;

import lombok.Data;

@Data
public class Notification {
    private String userFullName;
    private String id;
    private String uuid;
    private String userId;
    private String likeId;
    private String commentId;
    private String transactionId;
    private String status;
    private boolean isRead;
    private String createdAt;
    private String modifiedAt;

}
