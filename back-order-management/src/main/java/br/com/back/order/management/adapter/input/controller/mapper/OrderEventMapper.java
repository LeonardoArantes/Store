package br.com.back.order.management.adapter.input.controller.mapper;

import br.com.back.order.management.adapter.input.controller.dto.request.OrderEventRequest;
import br.com.back.order.management.adapter.input.controller.dto.request.OrderItemRequest;
import br.com.back.order.management.adapter.input.controller.dto.response.OrderEventResponse;
import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderEventException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.core.model.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderEventMapper {

    public OrderEvent toModel(OrderEventRequest request, String idempotencyKey) {
        OrderEventType eventType;
        try {
            eventType = OrderEventType.valueOf(request.eventType());
        } catch (IllegalArgumentException exception) {
            throw new InvalidOrderEventException(ErrorCode.UNSUPPORTED_EVENT_TYPE);
        }
        List<OrderItem> items = request.items() == null ? null : request.items().stream()
                .map(this::toItem).toList();
        return new OrderEvent(eventType, request.orderId(), request.supplier(), items, idempotencyKey);
    }

    private OrderItem toItem(OrderItemRequest request) {
        if (request == null || request.quantity() == null) {
            return null;
        }
        return new OrderItem(request.sku(), request.quantity(), request.unitPrice());
    }

    public OrderEventResponse toResponse(OrderEventResult result) {
        return new OrderEventResponse(result.orderId(), result.status(), result.orderValue());
    }
}
