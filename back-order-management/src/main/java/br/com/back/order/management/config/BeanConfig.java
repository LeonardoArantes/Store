package br.com.back.order.management.config;

import br.com.back.order.management.adapter.output.logger.LoggerAdapter;
import br.com.back.order.management.core.usecase.ProcessOrderEventUsecase;
import br.com.back.order.management.core.validation.Validation;
import br.com.back.order.management.port.input.ProcessOrderEventInputPort;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class BeanConfig {
    @Bean
    Validation validation() {
        return new Validation();
    }

    @Bean
    OrderLoggerOutputPort orderLoggerOutputPort() {
        return new LoggerAdapter(ProcessOrderEventUsecase.class);
    }

    @Bean
    ProcessOrderEventInputPort processOrderEventInputPort(OrderRepositoryOutputPort repository,
                                                          StockMessagePublisherOutputPort publisher,
                                                          OrderLoggerOutputPort logger,
                                                          PlatformTransactionManager transactionManager,
                                                          Validation validation) {
        ProcessOrderEventUsecase usecase = new ProcessOrderEventUsecase(repository, publisher, logger, validation);
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        return event -> transaction.execute(status -> usecase.process(event));
    }
}
