package br.com.back.stock.management.core.exception;

public class ProductSkuNotFoundException extends RuntimeException {
    public ProductSkuNotFoundException(String sku) {
        super("Product SKU does not exist: " + sku);
    }
}
