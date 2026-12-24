package framework.api.model.response;

import lombok.Data;

@Data
public class PageData {
    private int page;
    private int limit;
    private boolean hasNextPages;
    private int totalPages;

}
