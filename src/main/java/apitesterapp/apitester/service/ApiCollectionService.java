package apitesterapp.apitester.service;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import apitesterapp.apitester.dto.request.ApiCollectionRequest;
import apitesterapp.apitester.dto.request.ApiTestRequest;
import apitesterapp.apitester.dto.request.CollectionDocumentationRequest;
import apitesterapp.apitester.dto.response.ApiCollectionResponse;
import apitesterapp.apitester.dto.response.ApiTestResponse;
import apitesterapp.apitester.dto.response.CollectionDocumentationResponse;
import apitesterapp.apitester.entity.ApiCollection;
import apitesterapp.apitester.entity.ApiCollectionDocumentation;
import apitesterapp.apitester.entity.User;
import apitesterapp.apitester.repository.ApiCollectionDocumentationRepository;
import apitesterapp.apitester.repository.ApiCollectionRepository;
import apitesterapp.apitester.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApiCollectionService {

    private final ApiCollectionRepository collectionRepository;
    private final ApiCollectionDocumentationRepository documentationRepository;
    private final UserRepository userRepository;
    private final ApiTestService apiTestService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ApiCollectionResponse create(ApiCollectionRequest request) {
        ApiCollection collection = new ApiCollection();
        applyRequest(collection, request);
        return toResponse(collectionRepository.save(collection));
    }

    @Transactional(readOnly = true)
    public List<ApiCollectionResponse> getByUser(Long userId) {
        return collectionRepository.findAllByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApiCollectionResponse getById(Long id) {
        return toResponse(findCollection(id));
    }

    @Transactional
    public ApiCollectionResponse update(Long id, ApiCollectionRequest request) {
        ApiCollection collection = findCollection(id);
        applyRequest(collection, request);
        return toResponse(collectionRepository.save(collection));
    }

    @Transactional
    public void delete(Long id) {
        if (!collectionRepository.existsById(id)) {
            throw new ApiTesterException(ResponseCodePool.COLLECTION_NOT_FOUND);
        }
        collectionRepository.deleteById(id);
    }

    @Transactional
    public CollectionDocumentationResponse updateDocumentation(Long collectionId, CollectionDocumentationRequest request) {
        ApiCollection collection = findCollection(collectionId);
        ApiCollectionDocumentation documentation = documentationRepository.findByCollectionId(collectionId)
                .orElseGet(() -> {
                    ApiCollectionDocumentation newDocumentation = new ApiCollectionDocumentation();
                    newDocumentation.setCollection(collection);
                    collection.setDocumentation(newDocumentation);
                    return newDocumentation;
                });

        documentation.setDescription(request.getDescription());
        return toDocumentationResponse(documentationRepository.save(documentation));
    }

    @Transactional(readOnly = true)
    public CollectionDocumentationResponse getDocumentation(Long collectionId) {
        return documentationRepository.findByCollectionId(collectionId)
                .map(this::toDocumentationResponse)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.COLLECTION_NOT_FOUND));
    }

    @Transactional
    public ApiTestResponse execute(Long id) {
        ApiCollection collection = findCollection(id);
        return apiTestService.executeRequests(toApiTestRequest(collection));
    }

    private void applyRequest(ApiCollection collection, ApiCollectionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.USER_NOT_FOUND));

        collection.setUser(user);
        collection.setName(request.getName());
        collection.setMethod(request.getMethod());
        collection.setUrl(request.getUrl());
        collection.setParamsJson(writeMap(request.getParams()));
        collection.setHeadersJson(writeMap(request.getHeaders()));
        collection.setRequestBody(request.getJsonBody());
        collection.setRequestCount(request.getRequestCount() == null ? 1 : request.getRequestCount());
        collection.setExcelTemplateId(request.getExcelTemplateId());

        if (request.getDescription() != null) {
            ApiCollectionDocumentation documentation = collection.getDocumentation();
            if (documentation == null) {
                documentation = new ApiCollectionDocumentation();
                documentation.setCollection(collection);
                collection.setDocumentation(documentation);
            }
            documentation.setDescription(request.getDescription());
        }
    }

    private ApiTestRequest toApiTestRequest(ApiCollection collection) {
        ApiTestRequest request = new ApiTestRequest();
        request.setUrl(collection.getUrl());
        request.setMethod(collection.getMethod());
        request.setParams(readMap(collection.getParamsJson()));
        request.setHeaders(readMap(collection.getHeadersJson()));
        request.setJsonBody(collection.getRequestBody());
        request.setRequestCount(collection.getRequestCount());
        request.setExcelTemplateId(collection.getExcelTemplateId());
        return request;
    }

    private ApiCollection findCollection(Long id) {
        return collectionRepository.findById(id)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.COLLECTION_NOT_FOUND));
    }

    private ApiCollectionResponse toResponse(ApiCollection collection) {
        ApiCollectionDocumentation documentation = collection.getDocumentation();
        return ApiCollectionResponse.builder()
                .id(collection.getId())
                .userId(collection.getUser() == null ? null : collection.getUser().getId())
                .name(collection.getName())
                .url(collection.getUrl())
                .method(collection.getMethod())
                .params(readMap(collection.getParamsJson()))
                .headers(readMap(collection.getHeadersJson()))
                .jsonBody(collection.getRequestBody())
                .requestCount(collection.getRequestCount())
                .excelTemplateId(collection.getExcelTemplateId())
                .description(documentation == null ? null : documentation.getDescription())
                .createdAt(collection.getCreatedAt())
                .updatedAt(collection.getUpdatedAt())
                .build();
    }

    private CollectionDocumentationResponse toDocumentationResponse(ApiCollectionDocumentation documentation) {
        return CollectionDocumentationResponse.builder()
                .id(documentation.getId())
                .collectionId(documentation.getCollection() == null ? null : documentation.getCollection().getId())
                .description(documentation.getDescription())
                .createdAt(documentation.getCreatedAt())
                .updatedAt(documentation.getUpdatedAt())
                .build();
    }

    private String writeMap(Map<String, String> value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new ApiTesterException(ResponseCodePool.INVALID_REQUEST, ex.getMessage());
        }
    }

    private Map<String, String> readMap(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (IOException ex) {
            throw new ApiTesterException(ResponseCodePool.INVALID_REQUEST, ex.getMessage());
        }
    }
}
