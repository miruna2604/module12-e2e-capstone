package framework.api.validations.database;

import framework.api.utils.DateUtils;
import framework.databaseUtils.model.CommonRowFields;
import org.assertj.core.api.SoftAssertions;

public abstract class CommonValidations {

    private static final String UUID_FORMAT =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    protected static void validateCommonFields(CommonRowFields row, SoftAssertions softly) {
        softly.assertThat(row.getId()).as("ID").isNotNull();
        softly.assertThat(row.getUuid()).as("UUID").isNotNull().matches(UUID_FORMAT);
        softly.assertThat(DateUtils.isDateWithinToleranceFromNow(row.getCreatedAt(), 50))
                .as("Created at").isTrue();
        softly.assertThat(DateUtils.isDateWithinToleranceFromNow(row.getModifiedAt(), 50))
                .as("Modified at").isTrue();
    }
}
