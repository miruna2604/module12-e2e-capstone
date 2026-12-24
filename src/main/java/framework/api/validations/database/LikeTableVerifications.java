package framework.api.validations.database;

import framework.databaseUtils.model.LikeRow;
import org.assertj.core.api.SoftAssertions;

public class LikeTableVerifications extends CommonValidations {

    public void validateTableRow(LikeRow likeRow, String userId, String transactionId) {
        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(likeRow, softAssertions);
        softAssertions.assertThat(likeRow.getUserId()).as("User ID").isEqualTo(userId);
        softAssertions.assertThat(likeRow.getLikeId()).as("Like ID").isNotNull();
        softAssertions.assertThat(likeRow.getTransactionId()).as("Transaction ID").isEqualTo(transactionId);
        softAssertions.assertThat(likeRow.getIsRead()).as("Is Read").isEqualTo(Boolean.FALSE);
        softAssertions.assertAll();
    }
}
