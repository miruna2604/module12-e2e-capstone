package framework.api.validations.database;

import framework.databaseUtils.model.BankAccountRow;
import org.assertj.core.api.SoftAssertions;

public class BankAccountTableValidations extends CommonValidations{

    public void validateTableRow(BankAccountRow bankAccountRow, String expectedUserId, String expectedBankName, String expectedAccountNumber, String expectedRoutingNumber, boolean isBankAccountDeleted) {

        SoftAssertions softAssertions = new SoftAssertions();
        validateCommonFields(bankAccountRow, softAssertions);
        softAssertions.assertThat(bankAccountRow.getUserId()).as("ID").isEqualTo(expectedUserId);
        softAssertions.assertThat(bankAccountRow.getBankName()).as("Bank Name").isEqualTo(expectedBankName);
        softAssertions.assertThat(bankAccountRow.getAccountNumber()).as("Account Number").isEqualTo(expectedAccountNumber);
        softAssertions.assertThat(bankAccountRow.getRoutingNumber()).as("Routing number").isEqualTo(expectedRoutingNumber);
        softAssertions.assertThat(bankAccountRow.getIsDeleted()).as("Is bank account deleted").isEqualTo(isBankAccountDeleted);
        softAssertions.assertAll();
    }

}
