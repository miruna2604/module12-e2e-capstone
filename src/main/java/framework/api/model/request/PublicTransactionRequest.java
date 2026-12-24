package framework.api.model.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicTransactionRequest {
    private Integer page;
    private Integer limit;
}
