package br.com.back.order.management.core.exception;

public class StockMessagePublicationException extends OrderManagementException {
    public StockMessagePublicationException(Throwable cause) {
        super(ErrorCode.STOCK_MESSAGE_NOT_PUBLISHED, cause);
    }
}
