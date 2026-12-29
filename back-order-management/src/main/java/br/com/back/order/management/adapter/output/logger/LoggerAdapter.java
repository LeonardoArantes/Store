package br.com.back.order.management.adapter.output.logger;

import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggerAdapter implements OrderLoggerOutputPort {
    private final Logger logger;

    public LoggerAdapter(Class<?> source) {
        logger = LoggerFactory.getLogger(source);
    }

    @Override
    public void info(String message, Object... arguments) {
        logger.info(message, arguments);
    }

    @Override
    public void warn(String message, Object... arguments) {
        logger.warn(message, arguments);
    }

    @Override
    public void error(String message, Object... arguments) {
        logger.error(message, arguments);
    }
}
