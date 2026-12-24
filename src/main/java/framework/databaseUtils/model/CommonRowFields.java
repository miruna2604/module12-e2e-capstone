package framework.databaseUtils.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonRowFields {
    private String id;
    private String uuid;
    private String createdAt;
    private String modifiedAt;
}
