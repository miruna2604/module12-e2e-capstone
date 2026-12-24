package framework.api.model.request;

import lombok.Getter;

@Getter
public class LoginRequest {
    private String type = "LOGIN";
    private String username;
    private String password;


    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

}
