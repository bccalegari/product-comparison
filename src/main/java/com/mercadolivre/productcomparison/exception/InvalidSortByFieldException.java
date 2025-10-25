package com.mercadolivre.productcomparison.exception;

import org.springframework.http.HttpStatus;

public class InvalidSortByFieldException extends ApiException {
    public InvalidSortByFieldException(String message) {
        super(message, HttpStatus.BAD_REQUEST.value());
    }
}
