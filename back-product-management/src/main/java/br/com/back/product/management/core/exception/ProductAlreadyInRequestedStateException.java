package br.com.back.product.management.core.exception;

public class ProductAlreadyInRequestedStateException extends RuntimeException {

    public ProductAlreadyInRequestedStateException(boolean isActive) {
        super(isActive ? "The product is already active" : "The product is already discontinued");
    }
}
