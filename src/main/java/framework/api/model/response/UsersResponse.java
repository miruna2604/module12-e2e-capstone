package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class UsersResponse {
    private transient int statusCode;
    private List<User> results;

}
