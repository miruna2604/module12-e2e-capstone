package framework.api.validations.apiResponse;

import framework.api.model.response.CreateUserResponse;
import framework.apiConfigs.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateUserResponseValidation {

    public static void validateResponse(CreateUserResponse createUserResponse) {
        assertThat(createUserResponse.getStatusCode())
                .as("Account creation status code")
                .isEqualTo(HttpStatus.CREATED.getCode());
        assertThat(createUserResponse.getUser()).as("Created account").isNotNull();
    }
}
