package br.com.back.order.management.adapter.input.controller.dto.response;

import br.com.back.order.management.core.model.OrderStatus;

import java.math.BigDecimal;

public record OrderEventResponse(Long orderId, OrderStatus status, BigDecimal orderValue) {
}
