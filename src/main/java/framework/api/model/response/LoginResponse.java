package framework.api.model.response;

import lombok.Data;

@Data
public class LoginResponse {
    private transient int statusCode;
    private User user;
    private String connectSidCookie;
    private String message;

}
