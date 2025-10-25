package com.mercadolivre.productcomparison.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException {
    public static final String GENERIC_ERROR_MESSAGE = "An unexpected error occurred. Please try again later.";
    protected int httpStatus = HttpStatus.INTERNAL_SERVER_ERROR.value();

    public ApiException() {
        super(GENERIC_ERROR_MESSAGE);
    }

    public ApiException(String message, int status) {
        super(message);
        this.httpStatus = status;
    }
}
