package framework.api.validations.database;

import framework.databaseUtils.model.NotificationRow;
import org.assertj.core.api.SoftAssertions;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class NotificationTableVerifications extends CommonValidations {

    public static void validateTableRows(List<NotificationRow> notificationRowList, String receiverId, Set<String> expectedTransactionIds, Set<String> likedTransactionIds) {
        assertThat(notificationRowList)
                .as("Notification row count for receiver")
                .hasSize(expectedTransactionIds.size() + likedTransactionIds.size());
        Set<String> actualTransactionIds = notificationRowList.stream()
                .map(NotificationRow::getTransactionId)
                .collect(Collectors.toSet());
        assertThat(actualTransactionIds)
                .as("Notification transaction IDs compared with the created transactions")
                .isEqualTo(expectedTransactionIds);
        SoftAssertions verifyNotificationTable = new SoftAssertions();
        notificationRowList.forEach(notificationRow -> {
            validateCommonFields(notificationRow, verifyNotificationTable);
            verifyNotificationTable.assertThat(notificationRow.getUserId()).as("User ID").isEqualTo(receiverId);
            verifyNotificationTable.assertThat(notificationRow.getTransactionId()).as("Transaction ID").isIn(expectedTransactionIds);


            if (notificationRow.getLikeId() != null && likedTransactionIds.contains(notificationRow.getTransactionId())) {
                verifyNotificationTable.assertThat(notificationRow.getStatus()).as("Transaction status for liked transaction").isNull();
            } else {
                verifyNotificationTable.assertThat(notificationRow.getStatus()).as("Transaction status").isEqualTo("received");
            }

        });
        verifyNotificationTable.assertAll();
    }

}
