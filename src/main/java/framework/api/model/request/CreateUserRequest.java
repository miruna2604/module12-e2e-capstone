package framework.api.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateUserRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private Long balance;

    public CreateUserRequest() {
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        String password = "TestPass!" + uniqueId;
        this.firstName = RandomStringUtils.secure().nextAlphabetic(8);
        this.lastName = RandomStringUtils.secure().nextAlphabetic(8);
        this.username = "api-test-" + uniqueId;
        this.email = "api-test-" + uniqueId + "@example.com";
        this.password = password;
        this.confirmPassword = password;
        this.balance = 0L;
    }

    public CreateUserRequest(Long balance) {
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        String password = "P@ssword03";
        this.firstName = RandomStringUtils.secure().nextAlphabetic(8);
        this.lastName = RandomStringUtils.secure().nextAlphabetic(8);
        this.username = "api-test-" + uniqueId;
        this.email = "api-test-" + uniqueId + "@example.com";
        this.password = password;
        this.confirmPassword = password;
        this.balance = balance;
    }
}
