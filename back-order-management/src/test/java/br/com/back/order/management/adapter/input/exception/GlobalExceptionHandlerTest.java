package br.com.back.order.management.adapter.input.exception;

import br.com.back.order.management.adapter.input.controller.dto.request.OrderEventRequest;
import br.com.back.order.management.adapter.input.controller.dto.request.OrderItemRequest;
import br.com.back.order.management.adapter.output.messaging.StockUpdateMessage;
import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderEventException;
import br.com.back.order.management.core.exception.InvalidOrderTransitionException;
import br.com.back.order.management.core.exception.OrderNotFoundException;
import br.com.back.order.management.core.exception.ReceivedItemsMismatchException;
import br.com.back.order.management.core.exception.StockMessagePublicationException;
import br.com.back.order.management.core.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler(messageSource());

    @Test
    void mapsInvalidRequestTo400() {
        var response = handler.handleBadRequest(new InvalidOrderEventException(ErrorCode.ORDER_ID_REQUIRED));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("orderId is required.", message(response));
    }

    @Test
    void doesNotExposeInternalMessageOfUnreadableRequest() {
        var response = handler.handleUnreadableRequest(new IllegalArgumentException("internal detail"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request body.", message(response));
    }

    @Test
    void mapsAndSortsAllValidationErrors() {
        var target = new Object();
        var binding = new BeanPropertyBindingResult(target, "request");
        binding.addError(new FieldError("request", "supplier", "supplier required"));
        binding.addError(new FieldError("request", "eventType", "eventType required"));
        var response = handler.handleValidation(new MethodArgumentNotValidException(null, binding));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("eventType", response.getBody().errors().getFirst().field());
        assertEquals(2, response.getBody().errors().size());
    }

    @Test
    void mapsOrderNotFoundTo404() {
        var response = handler.handleNotFound(new OrderNotFoundException(1234L));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Order 1234 was not found.", message(response));
    }

    @Test
    void mapsInvalidTransitionTo409() {
        var response = handler.handleConflict(new InvalidOrderTransitionException(
                ErrorCode.INVALID_STATUS_FOR_EVENT, OrderStatus.ORDER_CANCELED));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Order status ORDER_CANCELED does not allow this event.", message(response));
    }

    @Test
    void mapsInvoiceMismatchTo422() {
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, handler.handleMismatch(new ReceivedItemsMismatchException()).getStatusCode());
    }

    @Test
    void mapsStockPublishFailureTo503() {
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
                handler.handlePublishFailure(new StockMessagePublicationException(new IllegalStateException())).getStatusCode());
    }

    @Test
    void distinguishesMissingProductSkuConstraintFromOtherDatabaseConflicts() {
        var skuError = handler.handleDataConflict(new DataIntegrityViolationException("fk",
                new SQLException("violates constraint fk_order_items_product_sku", "23503")));
        var otherError = handler.handleDataConflict(new DataIntegrityViolationException("unique"));
        assertEquals(HttpStatus.NOT_FOUND, skuError.getStatusCode());
        assertEquals(HttpStatus.CONFLICT, otherError.getStatusCode());
        assertEquals("SKU was not found in Product.", message(skuError));
        assertEquals("Order violates a database constraint.", message(otherError));
    }

    @Test
    void everyErrorCodeHasAMessage() throws IllegalAccessException {
        for (Field field : ErrorCode.class.getFields()) {
            assertFalse(messageSource().getMessage((String) field.get(null), null, Locale.ENGLISH).isBlank());
        }
    }

    @Test
    void validationAnnotationsResolveTheirCodes() {
        try (var validator = new LocalValidatorFactoryBean()) {
            validator.setValidationMessageSource(messageSource());
            validator.afterPropertiesSet();

            assertEquals(Set.of("eventType is required.", "supplier is required.", "SKU is required.",
                            "SKU may contain only letters, digits, and hyphens.", "quantity is required."),
                    messages(validator, new OrderEventRequest(" ", null, null,
                            List.of(new OrderItemRequest(" ", null, null)))));
            assertEquals(Set.of("supplier must not exceed 255 characters.", "quantity must be greater than zero."),
                    messages(validator, new OrderEventRequest("ORDER_ISSUED", "s".repeat(256), null,
                            List.of(new OrderItemRequest("SKU-1", 0, null)))));
            assertEquals(Set.of("messageId is required.", "SKU is required.", "batch is required.",
                            "amount_stock is required.", "unit_value is required."),
                    messages(validator, new StockUpdateMessage(null, null, null, null, null)));
            assertEquals(Set.of("SKU may contain only letters, digits, and hyphens.",
                            "batch may contain only letters, digits, and hyphens.",
                            "amount_stock must not be negative.", "unit_value must not be negative."),
                    messages(validator, new StockUpdateMessage("id", "bad_sku", "bad_batch", -1, new BigDecimal("-1"))));
        }
    }

    @Test
    void skuAcceptsAtMost50Characters() {
        try (var validator = new LocalValidatorFactoryBean()) {
            validator.setValidationMessageSource(messageSource());
            validator.afterPropertiesSet();

            assertEquals(Set.of(), messages(validator, new OrderItemRequest("A".repeat(50), 1, null)));
            assertEquals(Set.of("SKU must not exceed 50 characters."),
                    messages(validator, new OrderItemRequest("A".repeat(51), 1, null)));
        }
    }

    private static Set<String> messages(LocalValidatorFactoryBean validator, Object target) {
        return validator.validate(target).stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toSet());
    }

    private static String message(ResponseEntity<GlobalExceptionHandler.ErrorResponse> response) {
        return response.getBody().errors().getFirst().message();
    }

    private static ResourceBundleMessageSource messageSource() {
        var source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        return source;
    }
}
