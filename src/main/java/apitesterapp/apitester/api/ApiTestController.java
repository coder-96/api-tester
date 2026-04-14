package apitesterapp.apitester.api;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.dto.request.ApiTestRequest;
import apitesterapp.apitester.dto.response.ApiTestResponse;
import apitesterapp.apitester.dto.response.ExcelTemplateResponse;
import apitesterapp.apitester.service.ApiTestService;
import apitesterapp.apitester.service.ExcelService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class ApiTestController {

    private final ApiTestService apiTestService;
    private final ExcelService excelService;

    @Operation(summary = "execute test")
    @PostMapping("/execute")
    public ResponseEntity<BaseResponse<ApiTestResponse>> executeTest(@Valid @RequestBody ApiTestRequest request) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Requests executed"
        );

        return ResponseEntity.ok(BaseResponse.<ApiTestResponse>builder()
                .info(info)
                .data(apiTestService.executeRequests(request))
                .build());
    }

    @Operation(summary = "export results to excel")
    @PostMapping("/export")
    public ResponseEntity<byte[]> exportResults(@RequestBody ApiTestResponse response) {
        byte[] excelBytes = excelService.exportResultsToExcel(response.getResults());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=api-test-results.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }

    @Operation(summary = "upload template")
    @PostMapping("/upload-template")
    public ResponseEntity<BaseResponse<ExcelTemplateResponse>> uploadTemplate(
            @RequestPart("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("userId") Long userId) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.CREATED.getCode(),
                "message", "Template uploaded"
        );

        return ResponseEntity.status(ResponseCodePool.CREATED.getHttpStatus())
                .body(BaseResponse.<ExcelTemplateResponse>builder()
                        .info(info)
                        .data(excelService.saveExcelTemplate(file, name, userId))
                        .build());
    }

    @Operation(summary = "list of templates")
    @GetMapping("/templates")
    public ResponseEntity<BaseResponse<List<ExcelTemplateResponse>>> getTemplates(@RequestParam("userId") Long userId) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Templates loaded"
        );

        return ResponseEntity.ok(BaseResponse.<List<ExcelTemplateResponse>>builder()
                .info(info)
                .data(excelService.getTemplatesByUser(userId))
                .build());
    }
}
