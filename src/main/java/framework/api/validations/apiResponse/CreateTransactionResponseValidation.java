package framework.api.validations.apiResponse;

import framework.api.model.response.CreateTransactionResponse;
import framework.api.model.response.Transaction;
import framework.apiConfigs.HttpStatus;
import org.assertj.core.api.SoftAssertions;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateTransactionResponseValidation {

    public static void validateResponse(CreateTransactionResponse createTransactionResponse,long expectedAmountInCents,String expectedDescription,
                                        String senderId,
                                        String receiverId) {
        assertThat(createTransactionResponse.getStatusCode())
                .as("Transaction creation status code")
                .isEqualTo(HttpStatus.OK.getCode());
        assertThat(createTransactionResponse.getTransaction()).as("Created transaction").isNotNull();

        Transaction transaction = createTransactionResponse.getTransaction();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(transaction.getId()).as("Created transaction ID").isNotBlank();
        softly.assertThat(transaction.getAmount()).as("Transaction amount in cents").isEqualTo(expectedAmountInCents);
        softly.assertThat(transaction.getDescription()).as("Transaction description").isEqualTo(expectedDescription);
        softly.assertThat(transaction.getSenderId()).as("Transaction sender ID").isEqualTo(senderId);
        softly.assertThat(transaction.getReceiverId()).as("Transaction receiver ID").isEqualTo(receiverId);
        softly.assertThat(transaction.getStatus()).as("Transaction status").isEqualTo("complete");
        softly.assertAll();
    }
}
