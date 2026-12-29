package br.com.back.order.management.adapter.output.messaging;

import br.com.back.order.management.core.exception.StockMessagePublicationException;
import br.com.back.order.management.core.model.OrderItem;
import tools.jackson.databind.json.JsonMapper;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RabbitStockMessagePublisherTest {
    private final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();

    @AfterEach
    void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void publishesValidStockMessage() {
        RabbitAmqpTemplate template = mock(RabbitAmqpTemplate.class);
        when(template.send(eq("stock-test"), any())).thenReturn(CompletableFuture.completedFuture(true));
        var publisher = new RabbitStockMessagePublisher(template, new JsonMapper(), validatorFactory.getValidator(), "stock-test");
        assertDoesNotThrow(() -> publisher.publish(new OrderItem("SKU-1", 4, new BigDecimal("3.25"))));
        verify(template, times(1)).send(eq("stock-test"), any());
    }

    @Test
    void retriesAndWrapsExhaustedPublishFailure() {
        RabbitAmqpTemplate template = mock(RabbitAmqpTemplate.class);
        when(template.send(eq("stock-test"), any())).thenThrow(new IllegalStateException("offline"));
        var publisher = new RabbitStockMessagePublisher(template, new JsonMapper(), validatorFactory.getValidator(), "stock-test");
        assertThrows(StockMessagePublicationException.class,
                () -> publisher.publish(new OrderItem("SKU-1", 1, new BigDecimal("1.00"))));
        verify(template, times(3)).send(eq("stock-test"), any());
    }

    @Test
    void rejectsInvalidMessageBeforePublishing() {
        RabbitAmqpTemplate template = mock(RabbitAmqpTemplate.class);
        var publisher = new RabbitStockMessagePublisher(template, new JsonMapper(), validatorFactory.getValidator(), "stock-test");
        assertThrows(StockMessagePublicationException.class,
                () -> publisher.publish(new OrderItem("bad_sku", 1, new BigDecimal("1.00"))));
        verifyNoInteractions(template);
    }

    @Test
    void retriesWhenBrokerReturnsFalse() {
        RabbitAmqpTemplate template = mock(RabbitAmqpTemplate.class);
        when(template.send(eq("stock-test"), any())).thenReturn(CompletableFuture.completedFuture(false));
        var publisher = new RabbitStockMessagePublisher(template, new JsonMapper(), validatorFactory.getValidator(), "stock-test");
        assertThrows(StockMessagePublicationException.class,
                () -> publisher.publish(new OrderItem("SKU-1", 1, new BigDecimal("1.00"))));
        verify(template, times(3)).send(eq("stock-test"), any());
    }
}
