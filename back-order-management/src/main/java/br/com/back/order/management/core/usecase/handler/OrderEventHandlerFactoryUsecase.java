package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;

public class OrderEventHandlerFactoryUsecase {
    private final OrderRepositoryOutputPort orderRepository;
    private final StockMessagePublisherOutputPort stockPublisher;
    private final OrderLoggerOutputPort logger;

    public OrderEventHandlerFactoryUsecase(OrderRepositoryOutputPort orderRepository,
                                           StockMessagePublisherOutputPort stockPublisher,
                                           OrderLoggerOutputPort logger) {
        this.orderRepository = orderRepository;
        this.stockPublisher = stockPublisher;
        this.logger = logger;
    }

    public OrderEventHandlerUsecase create(OrderEventType eventType) {
        return switch (eventType) {
            case ORDER_ISSUED          -> new IssueOrderHandlerUsecase(orderRepository, logger);
            case ORDER_RECEIVED        -> new ReceiveOrderHandlerUsecase(orderRepository, logger);
            case ORDER_WAITING_PAYMENT -> new WaitPaymentHandlerUsecase(orderRepository, logger);
            case ORDER_FINALIZED       -> new FinalizeOrderHandlerUsecase(orderRepository, logger, stockPublisher);
            case ORDER_CANCELED        -> new CancelOrderHandlerUsecase(orderRepository, logger);
        };
    }
}
