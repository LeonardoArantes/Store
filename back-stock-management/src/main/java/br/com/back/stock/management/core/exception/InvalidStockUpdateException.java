package br.com.back.stock.management.core.exception;

public class InvalidStockUpdateException extends RuntimeException {
    public InvalidStockUpdateException(String message) {
        super(message);
    }
}
