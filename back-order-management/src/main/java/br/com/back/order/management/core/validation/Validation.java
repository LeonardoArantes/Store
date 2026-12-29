package br.com.back.order.management.core.validation;

import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderEventException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.core.model.OrderItem;

import java.util.HashSet;

public class Validation {

    public Validation() {
    }

    public void validate(OrderEvent event) {
        checkEventNull(event);

        if (isOrderIssued(event.eventType())) {
            validateOrderIssuedEvent(event);
            return;
        }

        validateOrderIdIsRequired(event);

        validateOrderReceivedEvent(event);
    }

    private void checkEventNull(OrderEvent event) {
        if (event == null || event.eventType() == null) {
            throw new InvalidOrderEventException(ErrorCode.UNSUPPORTED_EVENT_TYPE);
        }
    }

    private void validateOrderIssuedEvent(OrderEvent event) {
        checkOrderIdIsNull(event);

        checkIdempotencyKey(event);

        validateItems(event, true);
    }

    private boolean isOrderIssued(OrderEventType eventType) {
        return eventType == OrderEventType.ORDER_ISSUED;
    }

    private void checkIdempotencyKey(OrderEvent event) {
        if (event.idempotencyKey() == null || event.idempotencyKey().isBlank()
                || event.idempotencyKey().length() > 100)
            throw new InvalidOrderEventException(ErrorCode.INVALID_IDEMPOTENCY_KEY);
    }

    private void checkOrderIdIsNull(OrderEvent event) {
        if (event.orderId() != null) {
            throw new InvalidOrderEventException(ErrorCode.ORDER_ID_NOT_ALLOWED);
        }
    }

    private void validateOrderIdIsRequired(OrderEvent event) {
        if (event.orderId() == null) {
            throw new InvalidOrderEventException(ErrorCode.ORDER_ID_REQUIRED);

        }
    }

    private void validateOrderReceivedEvent(OrderEvent event) {
        if (event.eventType() == OrderEventType.ORDER_RECEIVED) {
            validateItems(event, false);
        }
    }

    private void validateItems(OrderEvent event, boolean requireUnitPrice) {
        isItemsNull(event);

        var skus = new HashSet<String>();

        for (OrderItem item : event.items()) {

            skuUnicityValidation(item, skus);

            priceValidation(item, requireUnitPrice);

        }
    }

    private void isItemsNull(OrderEvent event) {
        if (event.items() == null || event.items().isEmpty()) {
            throw new InvalidOrderEventException(ErrorCode.ITEMS_REQUIRED);
        }
    }

    private void priceValidation(OrderItem item, boolean requireUnitPrice) {
        if (requireUnitPrice && (item.unitPrice() == null || item.unitPrice().signum() <= 0
                || item.unitPrice().scale() > 2 || item.unitPrice().precision() > 19)) {
            throw new InvalidOrderEventException(ErrorCode.INVALID_UNIT_PRICE);
        }
    }

    private void skuUnicityValidation(OrderItem item, HashSet<String> skus) {
        if (!skus.add(item.sku())) {
            throw new InvalidOrderEventException(ErrorCode.REPEATED_SKU);
        }
    }
}
