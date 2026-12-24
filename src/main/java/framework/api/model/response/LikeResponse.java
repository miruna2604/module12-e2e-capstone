package framework.api.model.response;

import lombok.Data;

@Data
public class LikeResponse {
    private transient int statusCode;
    private String message;
    private String error;
}
