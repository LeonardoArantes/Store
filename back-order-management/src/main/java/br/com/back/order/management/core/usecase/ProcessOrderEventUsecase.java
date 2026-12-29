package br.com.back.order.management.core.usecase;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.usecase.handler.OrderEventHandlerFactoryUsecase;
import br.com.back.order.management.core.validation.Validation;
import br.com.back.order.management.port.input.ProcessOrderEventInputPort;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;

public class ProcessOrderEventUsecase implements ProcessOrderEventInputPort {
    private final OrderEventHandlerFactoryUsecase handlerFactory;
    private final OrderLoggerOutputPort logger;
    private final Validation validation;

    public ProcessOrderEventUsecase(OrderRepositoryOutputPort orderRepository,
                                    StockMessagePublisherOutputPort stockPublisher,
                                    OrderLoggerOutputPort logger,
                                    Validation validation) {
        this.handlerFactory = new OrderEventHandlerFactoryUsecase(orderRepository, stockPublisher, logger);
        this.logger = logger;
        this.validation = validation;
    }

    @Override
    public OrderEventResult process(OrderEvent event) {
        validation.validate(event);
        logger.info("Received order event type={} orderId={}", event.eventType(), event.orderId());
        return handlerFactory.create(event.eventType()).handle(event);
    }
}
