package apitesterapp.apitester.service;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import apitesterapp.apitester.dto.request.ApiTestRequest;
import apitesterapp.apitester.dto.response.ApiTestResponse;
import apitesterapp.apitester.entity.ApiRequestHistory;
import apitesterapp.apitester.repository.ApiRequestHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiTestService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ApiRequestHistoryRepository historyRepository;
    private final ExcelService excelService;

    public ApiTestResponse executeRequests(ApiTestRequest request) {
        validateUrl(request.getUrl());
        validateHttpMethod(request.getMethod());

        if (request.getRequestCount() == null || request.getRequestCount() < 1) {
            throw new ApiTesterException(ResponseCodePool.INVALID_REQUEST, "Request count must be greater than 0");
        }
        if (request.getRequestCount() > 1000) {
            throw new ApiTesterException(ResponseCodePool.INVALID_REQUEST, "Maximum request count is 1000");
        }

        String fullUrl = buildUrl(request.getUrl(), request.getParams());
        List<String> requestBodies = excelService.resolveRequestBodies(
                request.getExcelTemplateId(),
                request.getJsonBody(),
                request.getRequestCount()
        );

        ExecutorService executor = Executors.newFixedThreadPool(Math.min(request.getRequestCount(), 10));
        List<CompletableFuture<ApiTestResponse.SingleRequestResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < request.getRequestCount(); i++) {
                int requestNumber = i + 1;
                String body = requestBodies.get(i);
                futures.add(CompletableFuture.supplyAsync(
                        () -> executeSingleRequest(request.getMethod(), fullUrl, request.getHeaders(), body, requestNumber),
                        executor
                ));
            }

            List<ApiTestResponse.SingleRequestResult> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            saveHistory(request, results);

            long successCount = results.stream().filter(ApiTestResponse.SingleRequestResult::getSuccess).count();
            long errorCount = results.size() - successCount;
            long averageResponseTime = Math.round(results.stream()
                    .mapToLong(result -> result.getResponseTime() == null ? 0L : result.getResponseTime())
                    .average()
                    .orElse(0));

            return ApiTestResponse.builder()
                    .results(results)
                    .totalRequests(request.getRequestCount())
                    .successCount((int) successCount)
                    .errorCount((int) errorCount)
                    .averageResponseTime(averageResponseTime)
                    .build();
        } catch (Exception ex) {
            log.error("Error executing requests", ex);
            throw new ApiTesterException(ResponseCodePool.REQUEST_EXECUTION_ERROR, ex.getMessage());
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException ex) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private ApiTestResponse.SingleRequestResult executeSingleRequest(
            String method,
            String url,
            Map<String, String> customHeaders,
            String body,
            int requestNumber) {

        long startedAt = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            if (customHeaders != null) {
                customHeaders.forEach(headers::set);
            }
            if (!headers.containsKey(HttpHeaders.CONTENT_TYPE)) {
                headers.setContentType(MediaType.APPLICATION_JSON);
            }

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.valueOf(method.toUpperCase()),
                    new HttpEntity<>(body, headers),
                    String.class
            );

            return ApiTestResponse.SingleRequestResult.builder()
                    .requestNumber(requestNumber)
                    .statusCode(response.getStatusCode().value())
                    .responseBody(response.getBody())
                    .responseTime(System.currentTimeMillis() - startedAt)
                    .success(response.getStatusCode().is2xxSuccessful())
                    .build();
        } catch (HttpStatusCodeException ex) {
            return ApiTestResponse.SingleRequestResult.builder()
                    .requestNumber(requestNumber)
                    .statusCode(ex.getStatusCode().value())
                    .responseBody(ex.getResponseBodyAsString())
                    .responseTime(System.currentTimeMillis() - startedAt)
                    .success(false)
                    .errorMessage(ex.getMessage())
                    .build();
        } catch (ResourceAccessException ex) {
            return ApiTestResponse.SingleRequestResult.builder()
                    .requestNumber(requestNumber)
                    .statusCode(ResponseCodePool.TIMEOUT_ERROR.getHttpStatus().value())
                    .responseTime(System.currentTimeMillis() - startedAt)
                    .success(false)
                    .errorMessage("Timeout: " + ex.getMessage())
                    .build();
        } catch (RestClientException ex) {
            return ApiTestResponse.SingleRequestResult.builder()
                    .requestNumber(requestNumber)
                    .statusCode(ResponseCodePool.REQUEST_EXECUTION_ERROR.getHttpStatus().value())
                    .responseTime(System.currentTimeMillis() - startedAt)
                    .success(false)
                    .errorMessage(ex.getMessage())
                    .build();
        }
    }

    private void saveHistory(ApiTestRequest request, List<ApiTestResponse.SingleRequestResult> results) {
        try {
            ApiRequestHistory history = new ApiRequestHistory();
            history.setMethod(request.getMethod());
            history.setUrl(request.getUrl());
            history.setRequestBody(request.getJsonBody());
            history.setRequestCount(request.getRequestCount());

            if (!results.isEmpty()) {
                ApiTestResponse.SingleRequestResult firstResult = results.get(0);
                history.setStatusCode(firstResult.getStatusCode());
                history.setResponseBody(firstResult.getResponseBody());
                history.setResponseTime(firstResult.getResponseTime());
            }

            history.setResultsJson(objectMapper.writeValueAsString(results));
            historyRepository.save(history);
        } catch (Exception ex) {
            log.warn("Failed to save history: {}", ex.getMessage());
        }
    }

    private String buildUrl(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return baseUrl;
        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl);
        params.forEach(builder::queryParam);
        return builder.toUriString();
    }

    private void validateUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new ApiTesterException(ResponseCodePool.INVALID_URL, "URL must not be empty");
        }

        try {
            new URL(url);
        } catch (MalformedURLException ex) {
            throw new ApiTesterException(ResponseCodePool.INVALID_URL, "Invalid URL: " + url);
        }
    }

    private void validateHttpMethod(String method) {
        if (method == null || method.isBlank()) {
            throw new ApiTesterException(ResponseCodePool.UNSUPPORTED_METHOD, "HTTP method is required");
        }

        List<String> supportedMethods = List.of("GET", "POST", "PUT", "DELETE", "PATCH");
        if (!supportedMethods.contains(method.toUpperCase())) {
            throw new ApiTesterException(
                    ResponseCodePool.UNSUPPORTED_METHOD,
                    "Supported methods: " + String.join(", ", supportedMethods)
            );
        }
    }
}
