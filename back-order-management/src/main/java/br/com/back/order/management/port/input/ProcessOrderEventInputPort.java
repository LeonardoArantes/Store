package br.com.back.order.management.port.input;

import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;

public interface ProcessOrderEventInputPort {
    OrderEventResult process(OrderEvent event);
}
