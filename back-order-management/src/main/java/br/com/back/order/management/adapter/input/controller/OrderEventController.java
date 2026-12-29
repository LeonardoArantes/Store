package br.com.back.order.management.adapter.input.controller;

import br.com.back.order.management.adapter.input.controller.dto.request.OrderEventRequest;
import br.com.back.order.management.adapter.input.controller.dto.response.OrderEventResponse;
import br.com.back.order.management.adapter.input.controller.mapper.OrderEventMapper;
import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.port.input.ProcessOrderEventInputPort;
import br.com.back.order.management.adapter.input.controller.swagger.OrderEventSwagger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderEventController implements OrderEventSwagger {
    private static final String IDEMPOTENCY_KEY = "Idempotency-Key";
    private final ProcessOrderEventInputPort processOrderEvent;
    private final OrderEventMapper mapper;

    public OrderEventController(ProcessOrderEventInputPort processOrderEvent, OrderEventMapper mapper) {
        this.processOrderEvent = processOrderEvent;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<OrderEventResponse> process(OrderEventRequest request, String idempotencyKey) {
        var event = mapper.toModel(request, idempotencyKey);
        var result = processOrderEvent.process(event);
        HttpStatus status = event.eventType() == OrderEventType.ORDER_ISSUED
                ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(mapper.toResponse(result));
    }
}
