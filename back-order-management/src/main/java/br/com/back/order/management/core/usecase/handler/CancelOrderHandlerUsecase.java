package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderTransitionException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;

import java.time.LocalDateTime;

class CancelOrderHandlerUsecase extends ExistingOrderHandlerUsecase {
    CancelOrderHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger) {
        super(orderRepository, logger);
    }

    @Override
    protected void apply(PurchaseOrder order, OrderEvent event) {
        if (order.status() == OrderStatus.ORDER_FINALIZED || order.status() == OrderStatus.ORDER_CANCELED) {
            throw new InvalidOrderTransitionException(ErrorCode.ORDER_CANNOT_BE_CANCELED);
        }
        order.transitionTo(OrderStatus.ORDER_CANCELED, LocalDateTime.now());
    }
}
