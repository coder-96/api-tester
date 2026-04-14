package apitesterapp.apitester.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class ApiCollectionRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String name;

    @NotBlank
    private String url;

    @NotBlank
    private String method;

    private Map<String, String> params;

    private Map<String, String> headers;

    private String jsonBody;

    @Min(1)
    private Integer requestCount = 1;

    private Long excelTemplateId;

    private String description;
}
