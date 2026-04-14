package apitesterapp.apitester.api.advice;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@Slf4j
public class ControllerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Map<String, String>>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
                        (left, right) -> left
                ));
        return buildResponse(HttpStatus.BAD_REQUEST, ResponseCodePool.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<BaseResponse<String>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ResponseCodePool.MISSING_PARAMETER, ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<BaseResponse<String>> handleConstraintViolation(ConstraintViolationException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ResponseCodePool.VALIDATION_ERROR, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<BaseResponse<String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ResponseCodePool.INVALID_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse<String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ResponseCodePool.INVALID_REQUEST, "Invalid JSON format");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<BaseResponse<String>> handleEntityNotFound(EntityNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ResponseCodePool.USER_NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ApiTesterException.class)
    public ResponseEntity<BaseResponse<String>> handleApiTesterException(ApiTesterException ex) {
        return buildResponse(ex.getResponse().getHttpStatus(), ex.getResponse(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<String>> handleGeneralException(Exception ex) {
        log.error("Unexpected error", ex);
        return buildResponse(
                ResponseCodePool.UNDOCUMENTED_ERROR.getHttpStatus(),
                ResponseCodePool.UNDOCUMENTED_ERROR,
                ex.getMessage()
        );
    }

    private <T> ResponseEntity<BaseResponse<T>> buildResponse(HttpStatus status, ResponseCodePool code, T data) {
        Map<String, Serializable> info = Map.of(
                "code", code.getCode(),
                "message", code.getMessage()
        );

        return ResponseEntity.status(status)
                .body(BaseResponse.<T>builder()
                        .info(info)
                        .data(data)
                        .dateTime(LocalDateTime.now())
                        .build());
    }
}
