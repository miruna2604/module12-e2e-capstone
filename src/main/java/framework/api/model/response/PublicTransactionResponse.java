package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class PublicTransactionResponse {
    private PageData pageData;
    private List<PublicTransaction> results;

}
