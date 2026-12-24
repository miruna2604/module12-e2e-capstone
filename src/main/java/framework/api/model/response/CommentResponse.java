package framework.api.model.response;

import lombok.Data;

@Data
public class CommentResponse {
    private transient int statusCode;
    private String message;
}
