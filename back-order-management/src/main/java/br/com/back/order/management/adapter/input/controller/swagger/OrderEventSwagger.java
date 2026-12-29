package br.com.back.order.management.adapter.input.controller.swagger;

import br.com.back.order.management.adapter.input.controller.dto.request.OrderEventRequest;
import br.com.back.order.management.adapter.input.controller.dto.response.OrderEventResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/order/events")
public interface OrderEventSwagger {

    @PostMapping
    @Operation(summary = "Process a purchase order event")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Purchase order issued"),
            @ApiResponse(responseCode = "200", description = "Order event processed"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Invalid order transition"),
            @ApiResponse(responseCode = "422", description = "Invoice items do not match the order"),
            @ApiResponse(responseCode = "503", description = "Stock message could not be published")
    })
    ResponseEntity<OrderEventResponse> process(
            @Valid @RequestBody OrderEventRequest request,
            @Parameter(name = "Idempotency-Key", description = "Required for ORDER_ISSUED; ignored for other event types")
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey);
}
