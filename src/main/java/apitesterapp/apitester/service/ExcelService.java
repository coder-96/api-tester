package apitesterapp.apitester.service;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import apitesterapp.apitester.dto.response.ApiTestResponse;
import apitesterapp.apitester.dto.response.ExcelTemplateResponse;
import apitesterapp.apitester.entity.ExcelTemplate;
import apitesterapp.apitester.repository.ExcelTemplateRepository;
import apitesterapp.apitester.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelService {

    private final ExcelTemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public byte[] exportResultsToExcel(List<ApiTestResponse.SingleRequestResult> results) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("API Test Results");

            Row headerRow = sheet.createRow(0);
            String[] columns = {"No", "Status", "Response time (ms)", "Response body", "Error"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(getHeaderStyle(workbook));
            }

            int rowNum = 1;
            for (ApiTestResponse.SingleRequestResult result : results) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(result.getRequestNumber());
                row.createCell(1).setCellValue(result.getStatusCode() == null ? "" : String.valueOf(result.getStatusCode()));
                row.createCell(2).setCellValue(result.getResponseTime() == null ? 0L : result.getResponseTime());
                row.createCell(3).setCellValue(result.getResponseBody() == null ? "" : result.getResponseBody());
                row.createCell(4).setCellValue(result.getErrorMessage() == null ? "" : result.getErrorMessage());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            log.error("Error creating Excel export", ex);
            throw new ApiTesterException(ResponseCodePool.EXCEL_PROCESSING_ERROR);
        }
    }

    @Transactional
    public ExcelTemplateResponse saveExcelTemplate(MultipartFile file, String name, Long userId) {
        if (file.isEmpty()) {
            throw new ApiTesterException(ResponseCodePool.EXCEL_FILE_EMPTY);
        }

        try {
            List<Map<String, String>> rows = parseExcelFile(file);
            String jsonData = objectMapper.writeValueAsString(rows);

            ExcelTemplate template = new ExcelTemplate();
            template.setUser(userRepository.findById(userId)
                    .orElseThrow(() -> new ApiTesterException(ResponseCodePool.USER_NOT_FOUND)));
            template.setName(name);
            template.setTemplateData(jsonData);

            return toResponse(templateRepository.save(template));
        } catch (ApiTesterException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error saving Excel template", ex);
            throw new ApiTesterException(ResponseCodePool.EXCEL_PROCESSING_ERROR, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<ExcelTemplateResponse> getTemplatesByUser(Long userId) {
        return templateRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> resolveRequestBodies(Long templateId, String jsonBody, int requestCount) {
        if (templateId == null) {
            List<String> requestBodies = new ArrayList<>(requestCount);
            for (int i = 0; i < requestCount; i++) {
                requestBodies.add(jsonBody);
            }
            return requestBodies;
        }

        try {
            List<Map<String, String>> rows = objectMapper.readValue(
                    getTemplateData(templateId),
                    new TypeReference<>() {
                    }
            );

            if (rows.isEmpty()) {
                throw new ApiTesterException(ResponseCodePool.EXCEL_FILE_EMPTY, "Excel template has no rows");
            }

            List<String> requestBodies = new ArrayList<>(requestCount);
            for (int i = 0; i < requestCount; i++) {
                requestBodies.add(objectMapper.writeValueAsString(rows.get(i % rows.size())));
            }
            return requestBodies;
        } catch (IOException ex) {
            throw new ApiTesterException(ResponseCodePool.EXCEL_PROCESSING_ERROR, ex.getMessage());
        }
    }

    private String getTemplateData(Long templateId) {
        return templateRepository.findById(templateId)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.EXCEL_TEMPLATE_NOT_FOUND))
                .getTemplateData();
    }

    private ExcelTemplateResponse toResponse(ExcelTemplate template) {
        try {
            JsonNode rowsNode = objectMapper.readTree(template.getTemplateData());
            JsonNode requestBody = rowsNode;
            int rowCount = 0;

            if (rowsNode != null && rowsNode.isArray()) {
                rowCount = rowsNode.size();
                if (rowsNode.size() == 1) {
                    requestBody = rowsNode.get(0);
                }
            }

            return ExcelTemplateResponse.builder()
                    .id(template.getId())
                    .userId(template.getUser() == null ? null : template.getUser().getId())
                    .name(template.getName())
                    .rowCount(rowCount)
                    .requestBody(requestBody)
                    .createdAt(template.getCreatedAt())
                    .build();
        } catch (IOException ex) {
            throw new ApiTesterException(ResponseCodePool.EXCEL_PROCESSING_ERROR, ex.getMessage());
        }
    }

    private List<Map<String, String>> parseExcelFile(MultipartFile file) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return rows;
            }

            List<String> headers = new ArrayList<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell headerCell = headerRow.getCell(i);
                headers.add(headerCell == null ? "column_" + i : headerCell.getStringCellValue());
            }

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                Map<String, String> rowData = new HashMap<>();
                boolean hasData = false;
                for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                    Cell cell = row.getCell(colIndex);
                    String value = cell == null ? "" : getCellValueAsString(cell);
                    if (!value.isBlank()) {
                        hasData = true;
                    }
                    rowData.put(headers.get(colIndex), value);
                }

                if (hasData) {
                    rows.add(rowData);
                }
            }
        }

        return rows;
    }

    private String getCellValueAsString(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private CellStyle getHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
