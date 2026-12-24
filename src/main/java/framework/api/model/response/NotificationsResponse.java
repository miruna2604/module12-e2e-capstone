package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class NotificationsResponse {
    private List<Notification> results;
}
