package framework.api.validations.database;

import framework.databaseUtils.model.BankTransferRow;
import org.assertj.core.api.SoftAssertions;

public class BankTransferTableValidations extends CommonValidations {

    public void validateTableRow(BankTransferRow bankTransferRow, String expectedUserId, String expectedTransactionId, Long expectedAmount, String expectedType, String expectedSourceBankAccountId) {
        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(bankTransferRow, softAssertions);
        softAssertions.assertThat(bankTransferRow.getUserId()).as("User ID").isEqualTo(expectedUserId);
        softAssertions.assertThat(bankTransferRow.getTransactionId()).as("Transaction ID").isEqualTo(expectedTransactionId);
        softAssertions.assertThat(bankTransferRow.getAmount()).as("Amount").isEqualTo(expectedAmount);
        softAssertions.assertThat(bankTransferRow.getType()).as("Type").isEqualTo(expectedType);
        softAssertions.assertThat(bankTransferRow.getSource()).as("Source").isEqualTo(expectedSourceBankAccountId);
        softAssertions.assertAll();
    }
}
