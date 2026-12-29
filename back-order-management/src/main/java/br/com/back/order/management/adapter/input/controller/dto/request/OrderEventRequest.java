package br.com.back.order.management.adapter.input.controller.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public record OrderEventRequest(
        @NotBlank(message = "{0010}")
        String eventType,

        @NotBlank(message = "{0011}")
        @Length(min = 1, max = 255, message = "{0012}")
        String supplier,
        Long orderId,
        List<@Valid OrderItemRequest> items) {
}
