package br.com.back.order.management.core.usecase.handler;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;

public interface OrderEventHandlerUsecase {
    OrderEventResult handle(OrderEvent event);
}
