package apitesterapp.apitester.api;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.dto.request.ParameterDictionaryRequest;
import apitesterapp.apitester.dto.response.ParameterDictionaryResponse;
import apitesterapp.apitester.service.ParameterDictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/parameters")
@RequiredArgsConstructor
public class ParameterDictionaryController {

    private final ParameterDictionaryService parameterService;

    @Operation(summary = "create parameter dictionary item")
    @PostMapping
    public ResponseEntity<BaseResponse<ParameterDictionaryResponse>> create(
            @Valid @RequestBody ParameterDictionaryRequest request) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.CREATED.getCode(),
                "message", "Parameter created"
        );

        return ResponseEntity.status(ResponseCodePool.CREATED.getHttpStatus())
                .body(BaseResponse.<ParameterDictionaryResponse>builder()
                        .info(info)
                        .data(parameterService.create(request))
                        .build());
    }

    @Operation(summary = "list parameter dictionary by user")
    @GetMapping
    public ResponseEntity<BaseResponse<List<ParameterDictionaryResponse>>> getByUser(@RequestParam("userId") Long userId) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Parameters loaded"
        );

        return ResponseEntity.ok(BaseResponse.<List<ParameterDictionaryResponse>>builder()
                .info(info)
                .data(parameterService.getByUser(userId))
                .build());
    }

    @Operation(summary = "update parameter dictionary item")
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<ParameterDictionaryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ParameterDictionaryRequest request) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Parameter updated"
        );

        return ResponseEntity.ok(BaseResponse.<ParameterDictionaryResponse>builder()
                .info(info)
                .data(parameterService.update(id, request))
                .build());
    }

    @Operation(summary = "delete parameter dictionary item")
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> delete(@PathVariable Long id) {
        parameterService.delete(id);

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Parameter deleted"
        );

        return ResponseEntity.ok(BaseResponse.<Void>builder()
                .info(info)
                .build());
    }
}
