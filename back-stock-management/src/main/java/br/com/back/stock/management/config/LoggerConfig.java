package br.com.back.stock.management.config;

import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import br.com.back.stock.management.adapter.output.logger.LoggerAdapter;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class LoggerConfig {

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public StockLoggerOutputPort loggerOutputPort(InjectionPoint injectionPoint) {
        Class<?> clazz = injectionPoint.getMember().getDeclaringClass();
        return new LoggerAdapter(clazz);
    }
}
