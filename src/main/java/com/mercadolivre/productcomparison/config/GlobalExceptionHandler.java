package com.mercadolivre.productcomparison.config;

import com.mercadolivre.productcomparison.exception.ApiException;
import com.mercadolivre.productcomparison.model.ApiResponse;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.Objects;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private final Tracer tracer;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception exception) {
        log.error(exception.getMessage(), exception);
        var apiResponse = ApiResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ApiException.GENERIC_ERROR_MESSAGE
        );
        return ResponseEntity.status(apiResponse.error().status())
                .header("X-Request-ID", Objects.requireNonNull(tracer.currentSpan()).context().traceId())
                .body(apiResponse);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handleApiException(ApiException exception) {
        log.warn(exception.getMessage(), exception);
        var apiResponse = ApiResponse.error(exception);
        return ResponseEntity.status(apiResponse.error().status())
                .header("X-Request-ID", Objects.requireNonNull(tracer.currentSpan()).context().traceId())
                .body(apiResponse);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Object>> handleHandlerMethodValidationException(HandlerMethodValidationException exception) {
        log.error("Validation failed in method handler: {}", exception.getMessage(), exception);
        var errors = exception.getAllErrors()
                .stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();
        var httpStatus = HttpStatus.BAD_REQUEST.value();
        var apiResponse = ApiResponse.error(httpStatus, "Validation Error: " + errors);
        return ResponseEntity.status(httpStatus)
                .header("X-Request-ID", Objects.requireNonNull(tracer.currentSpan()).context().traceId())
                .body(apiResponse);
    }
}
