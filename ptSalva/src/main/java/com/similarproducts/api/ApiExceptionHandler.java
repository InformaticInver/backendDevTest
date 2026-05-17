package com.similarproducts.api;

import com.similarproducts.client.ProductClientException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ProductClientException.class)
    public ResponseEntity<Void> handleProductClientException(ProductClientException exception) {
        return ResponseEntity.status(resolveStatus(exception)).build();
    }

    private static HttpStatus resolveStatus(ProductClientException exception) {
        if (exception.isNotFound()) {
            return HttpStatus.NOT_FOUND;
        }
        if (exception.isServerError()) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return HttpStatus.BAD_GATEWAY;
    }
}
