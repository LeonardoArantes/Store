package br.com.back.order.management.port.output;

public interface OrderLoggerOutputPort {
    void info(String message, Object... arguments);
    void warn(String message, Object... arguments);
    void error(String message, Object... arguments);
}
