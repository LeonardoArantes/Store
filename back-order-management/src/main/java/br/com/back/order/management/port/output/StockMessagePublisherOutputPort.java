package br.com.back.order.management.port.output;

import br.com.back.order.management.core.model.OrderItem;

public interface StockMessagePublisherOutputPort {
    void publish(OrderItem item);
}
