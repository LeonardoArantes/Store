package br.com.back.stock.management.config;

import br.com.back.stock.management.core.usecase.UpdateStockUsecase;
import br.com.back.stock.management.port.input.UpdateStockInputPort;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import br.com.back.stock.management.port.output.StockOutputPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    UpdateStockInputPort updateStockInputPort(StockOutputPort stockOutputPort, StockLoggerOutputPort logger) {
        return new UpdateStockUsecase(stockOutputPort, logger);
    }

}
