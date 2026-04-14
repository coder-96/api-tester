package apitesterapp.apitester.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiTestResponse {

    private List<SingleRequestResult> results;
    private Integer totalRequests;
    private Integer successCount;
    private Integer errorCount;
    private Long averageResponseTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SingleRequestResult {
        private Integer requestNumber;
        private Integer statusCode;
        private String responseBody;
        private Long responseTime;
        private Boolean success;
        private String errorMessage;
    }
}
