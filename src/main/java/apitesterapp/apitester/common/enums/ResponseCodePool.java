package apitesterapp.apitester.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ResponseCodePool {

    SUCCESS(0, "Success", HttpStatus.OK),
    CREATED(1, "Created", HttpStatus.CREATED),
    INVALID_REQUEST(100, "Invalid request", HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR(101, "Validation error", HttpStatus.BAD_REQUEST),
    MISSING_PARAMETER(102, "Missing required parameter", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS(103, "Invalid email or password", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND(200, "User not found", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXISTS(201, "User with this email already exists", HttpStatus.CONFLICT),
    USER_IS_BLOCKED(202, "User is inactive", HttpStatus.FORBIDDEN),
    ACCESS_DENIED(203, "Access denied", HttpStatus.FORBIDDEN),
    REQUEST_EXECUTION_ERROR(300, "Request execution error", HttpStatus.BAD_GATEWAY),
    INVALID_URL(301, "Invalid URL", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_METHOD(302, "Unsupported HTTP method", HttpStatus.BAD_REQUEST),
    TIMEOUT_ERROR(303, "Request timeout", HttpStatus.GATEWAY_TIMEOUT),
    EXCEL_PROCESSING_ERROR(400, "Excel processing error", HttpStatus.BAD_REQUEST),
    EXCEL_TEMPLATE_NOT_FOUND(401, "Excel template not found", HttpStatus.NOT_FOUND),
    EXCEL_FILE_EMPTY(402, "Excel file is empty", HttpStatus.BAD_REQUEST),
    INVALID_EXCEL_FORMAT(403, "Invalid Excel file format", HttpStatus.BAD_REQUEST),
    HISTORY_NOT_FOUND(500, "Request history not found", HttpStatus.NOT_FOUND),
    COLLECTION_NOT_FOUND(600, "Collection not found", HttpStatus.NOT_FOUND),
    PARAMETER_NOT_FOUND(700, "Parameter not found", HttpStatus.NOT_FOUND),
    DATABASE_ERROR(900, "Database error", HttpStatus.INTERNAL_SERVER_ERROR),
    UNDOCUMENTED_ERROR(999, "Unexpected error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;
}
