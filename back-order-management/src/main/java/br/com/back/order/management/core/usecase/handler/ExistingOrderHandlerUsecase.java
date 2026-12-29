package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderTransitionException;
import br.com.back.order.management.core.exception.OrderNotFoundException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;

/** Common flow for events that change an order already stored: load, apply, save, log. */
abstract class ExistingOrderHandlerUsecase implements OrderEventHandlerUsecase {
    private final OrderRepositoryOutputPort orderRepository;
    private final OrderLoggerOutputPort logger;

    ExistingOrderHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger) {
        this.orderRepository = orderRepository;
        this.logger = logger;
    }

    @Override
    public final OrderEventResult handle(OrderEvent event) {
        PurchaseOrder order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new OrderNotFoundException(event.orderId()));
        OrderStatus previousStatus = order.status();

        apply(order, event);
        PurchaseOrder saved = orderRepository.save(order);
        afterSave(saved);

        logger.info("Order status changed orderId={} previousStatus={} status={}",
                saved.id(), previousStatus, saved.status());
        return OrderEventResult.from(saved);
    }

    protected abstract void apply(PurchaseOrder order, OrderEvent event);

    protected void afterSave(PurchaseOrder saved) {
        // Most events have no side effect after saving.
    }

    protected final void requireStatus(PurchaseOrder order, OrderStatus... allowedStatuses) {
        for (OrderStatus allowedStatus : allowedStatuses) {
            if (order.status() == allowedStatus) {
                return;
            }
        }
        throw new InvalidOrderTransitionException(
                ErrorCode.INVALID_STATUS_FOR_EVENT, order.status());
    }
}
