package com.api.ecommerce.order.exception;

public class InValidOrderStateException extends RuntimeException{
    public InValidOrderStateException(String message) {
        super(message);
    }
}
