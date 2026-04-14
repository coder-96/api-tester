package apitesterapp.apitester.api;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.dto.request.ApiCollectionRequest;
import apitesterapp.apitester.dto.request.CollectionDocumentationRequest;
import apitesterapp.apitester.dto.response.ApiCollectionResponse;
import apitesterapp.apitester.dto.response.ApiTestResponse;
import apitesterapp.apitester.dto.response.CollectionDocumentationResponse;
import apitesterapp.apitester.service.ApiCollectionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/collections")
@RequiredArgsConstructor
public class ApiCollectionController {

    private final ApiCollectionService collectionService;

    @Operation(summary = "create api collection")
    @PostMapping
    public ResponseEntity<BaseResponse<ApiCollectionResponse>> create(@Valid @RequestBody ApiCollectionRequest request) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.CREATED.getCode(),
                "message", "Collection created"
        );

        return ResponseEntity.status(ResponseCodePool.CREATED.getHttpStatus())
                .body(BaseResponse.<ApiCollectionResponse>builder()
                        .info(info)
                        .data(collectionService.create(request))
                        .build());
    }

    @Operation(summary = "list api collections by user")
    @GetMapping
    public ResponseEntity<BaseResponse<List<ApiCollectionResponse>>> getByUser(@RequestParam("userId") Long userId) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collections loaded"
        );

        return ResponseEntity.ok(BaseResponse.<List<ApiCollectionResponse>>builder()
                .info(info)
                .data(collectionService.getByUser(userId))
                .build());
    }

    @Operation(summary = "get api collection by id")
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ApiCollectionResponse>> getById(@PathVariable Long id) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection loaded"
        );

        return ResponseEntity.ok(BaseResponse.<ApiCollectionResponse>builder()
                .info(info)
                .data(collectionService.getById(id))
                .build());
    }

    @Operation(summary = "update api collection")
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<ApiCollectionResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ApiCollectionRequest request) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection updated"
        );

        return ResponseEntity.ok(BaseResponse.<ApiCollectionResponse>builder()
                .info(info)
                .data(collectionService.update(id, request))
                .build());
    }

    @Operation(summary = "delete api collection")
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> delete(@PathVariable Long id) {
        collectionService.delete(id);

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection deleted"
        );

        return ResponseEntity.ok(BaseResponse.<Void>builder()
                .info(info)
                .build());
    }

    @Operation(summary = "execute saved api collection")
    @PostMapping("/{id}/execute")
    public ResponseEntity<BaseResponse<ApiTestResponse>> execute(@PathVariable Long id) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection executed"
        );

        return ResponseEntity.ok(BaseResponse.<ApiTestResponse>builder()
                .info(info)
                .data(collectionService.execute(id))
                .build());
    }

    @Operation(summary = "get api collection documentation")
    @GetMapping("/{id}/documentation")
    public ResponseEntity<BaseResponse<CollectionDocumentationResponse>> getDocumentation(@PathVariable Long id) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection documentation loaded"
        );

        return ResponseEntity.ok(BaseResponse.<CollectionDocumentationResponse>builder()
                .info(info)
                .data(collectionService.getDocumentation(id))
                .build());
    }

    @Operation(summary = "update api collection documentation")
    @PutMapping("/{id}/documentation")
    public ResponseEntity<BaseResponse<CollectionDocumentationResponse>> updateDocumentation(
            @PathVariable Long id,
            @RequestBody CollectionDocumentationRequest request) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Collection documentation updated"
        );

        return ResponseEntity.ok(BaseResponse.<CollectionDocumentationResponse>builder()
                .info(info)
                .data(collectionService.updateDocumentation(id, request))
                .build());
    }
}
