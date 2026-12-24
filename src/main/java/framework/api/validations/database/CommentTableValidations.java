package framework.api.validations.database;

import framework.databaseUtils.model.CommentRow;
import org.assertj.core.api.SoftAssertions;

public class CommentTableValidations extends CommonValidations {

    public void validateTableRow(CommentRow commentRow, String expectedUserId, String expectedComment) {
        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(commentRow, softAssertions);
        softAssertions.assertThat(commentRow.getUserId()).as("User ID").isEqualTo(expectedUserId);
        softAssertions.assertThat(commentRow.getTransactionId()).as("Transaction ID").isNotNull();
        softAssertions.assertThat(commentRow.getContent()).as("Content").isEqualTo(expectedComment);
        softAssertions.assertAll();
    }
}
