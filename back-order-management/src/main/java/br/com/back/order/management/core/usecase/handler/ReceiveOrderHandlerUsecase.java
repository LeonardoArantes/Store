package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.exception.ReceivedItemsMismatchException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

class ReceiveOrderHandlerUsecase extends ExistingOrderHandlerUsecase {
    ReceiveOrderHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger) {
        super(orderRepository, logger);
    }

    @Override
    protected void apply(PurchaseOrder order, OrderEvent event) {
        requireStatus(order, OrderStatus.ORDER_ISSUED);
        // TODO: decide how to handle ordered SKUs omitted from the invoice; currently a SKU-set mismatch returns 422.
        if (!skus(order.items()).equals(skus(event.items()))) {
            throw new ReceivedItemsMismatchException();
        }
        order.replaceReceivedQuantities(event.items(), LocalDateTime.now());
    }

    private Set<String> skus(List<OrderItem> items) {
        return items.stream().map(OrderItem::sku).collect(Collectors.toSet());
    }
}
