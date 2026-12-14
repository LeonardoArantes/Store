package br.com.back.product.management.core.exception;

public class ProductAlreadyInRequestedStateException extends RuntimeException {

    private static final String PRODUCT_ALREADY_ACTIVE = "The product is already active";
    private static final String PRODUCT_ALREADY_DISCONTINUED = "The product is already discontinued";

    public ProductAlreadyInRequestedStateException(boolean isActive) {
        super(isActive ? PRODUCT_ALREADY_ACTIVE : PRODUCT_ALREADY_DISCONTINUED);
    }
}
