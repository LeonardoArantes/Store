package br.com.back.order.management.core.exception;

public class ReceivedItemsMismatchException extends OrderManagementException {
    public ReceivedItemsMismatchException() {
        super(ErrorCode.RECEIVED_ITEMS_MISMATCH);
    }
}
