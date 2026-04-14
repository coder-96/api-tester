package apitesterapp.apitester.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class ApiCollectionResponse {

    private Long id;
    private Long userId;
    private String name;
    private String url;
    private String method;
    private Map<String, String> params;
    private Map<String, String> headers;
    private String jsonBody;
    private Integer requestCount;
    private Long excelTemplateId;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
