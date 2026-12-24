package framework.api.model.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PublicTransaction {
    private transient int statusCode;
    private String receiverName;
    private String senderName;
    private String receiverAvatar;
    private String senderAvatar;
    private List<Map<String, Object>> likes;
    private List<PublicTransactionComment> comments;
    private String id;
    private String uuid;
    private String source;
    private long amount;
    private String description;
    private String privacyLevel;
    private String receiverId;
    private String senderId;
    private long balanceAtCompletion;
    private String status;
    private String requestStatus;
    private String requestResolvedAt;
    private String createdAt;
    private String modifiedAt;

}
