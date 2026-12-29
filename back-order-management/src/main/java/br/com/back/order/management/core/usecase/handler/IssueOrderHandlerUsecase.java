package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

class IssueOrderHandlerUsecase implements OrderEventHandlerUsecase {
    private final OrderRepositoryOutputPort orderRepository;
    private final OrderLoggerOutputPort logger;

    IssueOrderHandlerUsecase(OrderRepositoryOutputPort orderRepository, OrderLoggerOutputPort logger) {
        this.orderRepository = orderRepository;
        this.logger = logger;
    }

    @Override
    public OrderEventResult handle(OrderEvent event) {
        return orderRepository.findByIdempotencyKey(event.idempotencyKey())
                .map(OrderEventResult::from)
                .orElseGet(() -> create(event));
    }

    private OrderEventResult create(OrderEvent event) {
        // TODO: validate SKU existence and active status through Product after its GET-by-SKU endpoint is available.
        BigDecimal total = event.items().stream().map(OrderItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        PurchaseOrder order = new PurchaseOrder(null, event.supplier(), event.idempotencyKey(),
                LocalDate.now(), LocalDateTime.now(), OrderStatus.ORDER_ISSUED, total, event.items());
        PurchaseOrder saved = orderRepository.save(order);
        logger.info("Order created orderId={} status={} itemCount={}",
                saved.id(), saved.status(), saved.items().size());
        return OrderEventResult.from(saved);
    }
}
