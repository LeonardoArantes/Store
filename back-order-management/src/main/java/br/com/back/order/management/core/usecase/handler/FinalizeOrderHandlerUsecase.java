package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;

import java.time.LocalDateTime;

class FinalizeOrderHandlerUsecase extends ExistingOrderHandlerUsecase {
    private final StockMessagePublisherOutputPort stockPublisher;

    FinalizeOrderHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger,
                                StockMessagePublisherOutputPort stockPublisher) {
        super(orderRepository, logger);
        this.stockPublisher = stockPublisher;
    }

    @Override
    protected void apply(PurchaseOrder order, OrderEvent event) {
        requireStatus(order, OrderStatus.ORDER_WAITING_PAYMENT);
        order.transitionTo(OrderStatus.ORDER_FINALIZED, LocalDateTime.now());
    }

    @Override
    protected void afterSave(PurchaseOrder saved) {
        saved.items().forEach(stockPublisher::publish);
    }
}
