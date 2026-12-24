package framework.api.model.response;

import lombok.Data;

@Data
public class User {
    private String id;
    private String uuid;
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private String email;
    private String phoneNumber;
    private String avatar;
    private String defaultPrivacyLevel;
    private long balance;
    private String createdAt;
    private String modifiedAt;

}
