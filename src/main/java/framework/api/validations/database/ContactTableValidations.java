package framework.api.validations.database;

import framework.databaseUtils.model.ContactRow;
import org.assertj.core.api.SoftAssertions;

public class ContactTableValidations extends CommonValidations {

    public void validateTableRow(ContactRow contactRow, String expectedUserId, String expectedContactUserId) {
        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(contactRow, softAssertions);
        softAssertions.assertThat(contactRow.getUserId()).as("User ID").isEqualTo(expectedUserId);
        softAssertions.assertThat(contactRow.getContactUserId()).as("Contact user ID").isEqualTo(expectedContactUserId);
        softAssertions.assertAll();
    }
}
