package apitesterapp.apitester.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CollectionDocumentationResponse {

    private Long id;
    private Long collectionId;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
