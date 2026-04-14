package apitesterapp.apitester.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class ExcelTemplateResponse {
    Long id;
    Long userId;
    String name;
    Integer rowCount;
    JsonNode requestBody;
    LocalDateTime createdAt;
}
