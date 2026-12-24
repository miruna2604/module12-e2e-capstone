package framework.api.model.response;

import lombok.Data;

import java.util.List;

@Data
public class GraphQlError {
    private String message;
    private List<Location> locations;

    @Data
    public static class Location {
        private int line;
        private int column;
    }
}
