package br.com.back.order.management.adapter.output.messaging;

import br.com.back.order.management.core.exception.StockMessagePublicationException;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.validation.Validator;

import java.time.Duration;

@Component
public class RabbitStockMessagePublisher implements StockMessagePublisherOutputPort {
    private final RabbitAmqpTemplate template;
    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final String queueName;
    private final Retry retry;

    public RabbitStockMessagePublisher(RabbitAmqpTemplate template, ObjectMapper objectMapper, Validator validator,
                                       @Value("${stock.update.queue}") String queueName) {
        this.template = template;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.queueName = queueName;
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(200))
                .retryExceptions(RuntimeException.class)
                .build();
        this.retry = RetryRegistry.of(config).retry("stock-message-publish");
    }

    @Override
    public void publish(OrderItem item) {
        StockUpdateMessage message = StockUpdateMessage.from(item.sku(), item.quantity(), item.unitPrice());
        try {
            if (!validator.validate(message).isEmpty()) {
                throw new IllegalStateException("Stock update message does not match the Stock contract.");
            }
            Retry.decorateRunnable(retry, () -> send(message)).run();
        } catch (RuntimeException exception) {
            throw new StockMessagePublicationException(exception);
        }
    }

    private void send(StockUpdateMessage stockUpdate) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(stockUpdate);
            MessageProperties properties = new MessageProperties();
            properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            properties.setContentEncoding("UTF-8");
            Boolean accepted = template.send(queueName, new Message(payload, properties)).join();
            if (!Boolean.TRUE.equals(accepted)) {
                throw new IllegalStateException("RabbitMQ did not accept the stock update message.");
            }
        } catch (JacksonException exception) {
            throw new IllegalStateException("Stock update message could not be serialized.", exception);
        }
    }
}
