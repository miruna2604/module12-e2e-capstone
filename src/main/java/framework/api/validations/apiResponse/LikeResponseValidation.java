package framework.api.validations.apiResponse;

import framework.api.model.response.LikeResponse;
import framework.apiConfigs.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

public class LikeResponseValidation {

    public static void validateResponse(LikeResponse likeResponse){
        assertThat(likeResponse.getStatusCode()).as("Like status code").isEqualTo(HttpStatus.OK.getCode());
    }

}
