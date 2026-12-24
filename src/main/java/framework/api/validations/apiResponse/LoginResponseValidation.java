package framework.api.validations.apiResponse;

import framework.api.model.response.LoginResponse;
import framework.apiConfigs.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginResponseValidation {

    public static void validateResponse(LoginResponse loginResponse) {
        assertThat(loginResponse.getStatusCode()).as("Login status code").isEqualTo(HttpStatus.OK.getCode());
        assertThat(loginResponse.getUser()).as("User in the login response").isNotNull();
    }
}
