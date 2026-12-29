package br.com.back.order.management.adapter.input.controller;

import br.com.back.order.management.adapter.input.controller.dto.request.OrderEventRequest;
import br.com.back.order.management.adapter.input.controller.mapper.OrderEventMapper;
import br.com.back.order.management.adapter.input.exception.GlobalExceptionHandler;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.port.input.ProcessOrderEventInputPort;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderEventControllerTest {
    @Test
    void returnsCreatedForIssuedOrderAndPassesIdempotencyHeader() {
        ProcessOrderEventInputPort usecase = mock(ProcessOrderEventInputPort.class);
        when(usecase.process(any())).thenReturn(new OrderEventResult(12L, OrderStatus.ORDER_ISSUED,
                new BigDecimal("10.50")));
        var controller = new OrderEventController(usecase, new OrderEventMapper());
        var response = controller.process(new OrderEventRequest("ORDER_ISSUED", "supplier", null, null), "key-1");
        assertEquals(201, response.getStatusCode().value());
        assertEquals(12L, response.getBody().orderId());
        verify(usecase).process(argThat(event -> "key-1".equals(event.idempotencyKey())));
    }

    @Test
    void returnsOkForAlreadyCreatedOrderOrOtherEvent() {
        ProcessOrderEventInputPort usecase = mock(ProcessOrderEventInputPort.class);
        when(usecase.process(any())).thenReturn(new OrderEventResult(12L, OrderStatus.ORDER_APPROVED,
                new BigDecimal("10.50")));
        var controller = new OrderEventController(usecase, new OrderEventMapper());
        var response = controller.process(new OrderEventRequest("ORDER_WAITING_PAYMENT", null, 12L, null), null);
        assertEquals(200, response.getStatusCode().value());
        verify(usecase).process(any());
    }

    @Test
    void invalidSkuFormatIsRejectedWithoutCallingUsecase() throws Exception {
        ProcessOrderEventInputPort usecase = mock(ProcessOrderEventInputPort.class);
        var messages = new ResourceBundleMessageSource();
        messages.setBasename("messages");
        messages.setDefaultEncoding("UTF-8");

        try (var validator = new LocalValidatorFactoryBean()) {
            validator.setValidationMessageSource(messages);
            validator.afterPropertiesSet();
            var mvc = MockMvcBuilders.standaloneSetup(new OrderEventController(usecase, new OrderEventMapper()))
                    .setControllerAdvice(new GlobalExceptionHandler(messages))
                    .setValidator(validator)
                    .build();

            mvc.perform(post("/order/events")
                            .header("Idempotency-Key", "key-bad")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "eventType": "ORDER_ISSUED",
                                      "supplier": "supplier",
                                      "items": [{ "sku": "SKU_1", "quantity": 1, "unitPrice": 1.00 }]
                                    }
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.length()").value(1))
                    .andExpect(jsonPath("$.errors[0].field").value("items[0].sku"))
                    .andExpect(jsonPath("$.errors[0].message")
                            .value("SKU may contain only letters, digits, and hyphens."));
        }
        verifyNoInteractions(usecase);
    }
}
