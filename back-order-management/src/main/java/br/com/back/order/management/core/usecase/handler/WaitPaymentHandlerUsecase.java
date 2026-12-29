package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;

import java.time.LocalDateTime;

class WaitPaymentHandlerUsecase extends ExistingOrderHandlerUsecase {
    WaitPaymentHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger) {
        super(orderRepository, logger);
    }

    @Override
    protected void apply(PurchaseOrder order, OrderEvent event) {
        requireStatus(order, OrderStatus.ORDER_APPROVED, OrderStatus.ORDER_APPROVED_LESS_ITEMS);
        order.transitionTo(OrderStatus.ORDER_WAITING_PAYMENT, LocalDateTime.now());
    }
}
