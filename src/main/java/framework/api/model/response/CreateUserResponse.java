package framework.api.model.response;

import com.google.gson.JsonArray;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateUserResponse {
    private transient int statusCode;
    private User user;
    private JsonArray errors;
}
