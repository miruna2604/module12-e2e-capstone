package framework.api.validations.database;

import framework.api.model.request.CreateUserRequest;
import framework.databaseUtils.model.UserRow;
import org.assertj.core.api.SoftAssertions;

public class UserTableValidations extends CommonValidations {

    public static void validateTableRows(UserRow userRow, CreateUserRequest createUserRequest, long expectedBalance) {
        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(userRow, softAssertions);
        softAssertions.assertThat(userRow.getFirstName()).as("First name").isEqualTo(createUserRequest.getFirstName());
        softAssertions.assertThat(userRow.getLastName()).as("Last name").isEqualTo(createUserRequest.getLastName());
        softAssertions.assertThat(userRow.getEmail()).as("Email").isEqualTo(createUserRequest.getEmail());
        softAssertions.assertThat(userRow.getUsername()).as("Username").isEqualTo(createUserRequest.getUsername());
        softAssertions.assertThat(userRow.getPassword()).as("Password").isNotNull();
        softAssertions.assertThat(userRow.getBalance()).as("Balance").isEqualTo(expectedBalance);
        softAssertions.assertAll();
    }

}
