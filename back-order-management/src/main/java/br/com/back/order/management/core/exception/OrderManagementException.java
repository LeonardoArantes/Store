package br.com.back.order.management.core.exception;

/** Base exception that carries a message code; the text is resolved by the input adapter. */
public abstract class OrderManagementException extends RuntimeException {
    private final String code;
    private final transient Object[] arguments;

    protected OrderManagementException(String code, Object... arguments) {
        this(code, null, arguments);
    }

    protected OrderManagementException(String code, Throwable cause, Object... arguments) {
        super(code, cause);
        this.code = code;
        this.arguments = arguments;
    }

    public String getCode() {
        return code;
    }

    public Object[] getArguments() {
        return arguments;
    }
}
