package com.similarproducts.client;

public class ProductClientException extends RuntimeException {

    private final int status;

    public ProductClientException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public boolean isNotFound() {
        return status == 404;
    }

    public boolean isServerError() {
        return status >= 500;
    }
}
