package apitesterapp.apitester.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "api_request_history")
public class ApiRequestHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String method;

    @Column(nullable = false, length = 2000)
    private String url;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String requestBody;

    @Column(nullable = false)
    private Integer requestCount;

    private Integer statusCode;

    private Long responseTime;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String responseBody;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String resultsJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
