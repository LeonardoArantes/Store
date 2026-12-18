package br.com.back.stock.management.port.output;

public interface StockLoggerOutputPort {

    void info(String message, Object... args);

    void warn(String message, Object... args);

    void error(String message, Object... args);

    void error(String message, Throwable throwable, Object... args);
}
