package br.com.back.order.management.core.exception;

/** Codes of the messages declared in messages.properties. */
public final class ErrorCode {
    public static final String INVALID_REQUEST_BODY = "0018";
    public static final String UNSUPPORTED_EVENT_TYPE = "0019";
    public static final String INVALID_IDEMPOTENCY_KEY = "0020";
    public static final String ORDER_ID_NOT_ALLOWED = "0021";
    public static final String ORDER_ID_REQUIRED = "0022";
    public static final String ITEMS_REQUIRED = "0023";
    public static final String INVALID_UNIT_PRICE = "0024";
    public static final String REPEATED_SKU = "0025";
    public static final String ORDER_NOT_FOUND = "0026";
    public static final String ORDER_CANNOT_BE_CANCELED = "0027";
    public static final String INVALID_STATUS_FOR_EVENT = "0028";
    public static final String RECEIVED_ITEMS_MISMATCH = "0029";
    public static final String SKU_NOT_FOUND = "0030";
    public static final String DATABASE_CONSTRAINT_VIOLATION = "0031";
    public static final String STOCK_MESSAGE_NOT_PUBLISHED = "0032";

    private ErrorCode() {
    }
}
