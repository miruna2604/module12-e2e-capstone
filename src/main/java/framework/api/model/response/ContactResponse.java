package framework.api.model.response;

import lombok.Data;

@Data
public class ContactResponse {
    private transient int statusCode;
    private Contact contact;

    @Data
    public static class Contact {
        private String id;
        private String userId;
        private String contactUserId;
    }
}
