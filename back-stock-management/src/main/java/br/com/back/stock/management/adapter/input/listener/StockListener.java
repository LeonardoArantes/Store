package br.com.back.stock.management.adapter.input.listener;

import br.com.back.stock.management.adapter.input.listener.dto.request.StockUpdateRequest;
import br.com.back.stock.management.adapter.input.listener.mapper.StockMapper;
import br.com.back.stock.management.core.exception.InvalidStockUpdateException;
import br.com.back.stock.management.core.exception.ProductSkuNotFoundException;
import br.com.back.stock.management.port.input.UpdateStockInputPort;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.amqp.core.AmqpAcknowledgment;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class StockListener {
    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final UpdateStockInputPort updateStockInputPort;
    private final StockLoggerOutputPort logger;
    private final StockMapper mapper;

    public StockListener(
            ObjectMapper objectMapper,
            Validator validator,
            UpdateStockInputPort updateStockInputPort,
            StockLoggerOutputPort logger, StockMapper mapper) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.updateStockInputPort = updateStockInputPort;
        this.logger = logger;
        this.mapper = mapper;
    }

    @RabbitListener(queues = "${stock.update.queue}", ackMode = "MANUAL")
    public void receive(String payload, AmqpAcknowledgment acknowledgment) {
        try {
            StockUpdateRequest request = objectMapper.readValue(payload, StockUpdateRequest.class);

            if (request == null) {
                throw new InvalidStockUpdateException("message body must be a JSON object");
            }

            Set<ConstraintViolation<StockUpdateRequest>> violations = validator.validate(request);

            if (!violations.isEmpty()) {
                throw new InvalidStockUpdateException(Errors(violations));
            }

            updateStockInputPort.update(mapper.toModel(request));
            acknowledgment.acknowledge();
            logger.info("Stock update message acknowledged messageId={}", request.messageId());
        } catch (JsonProcessingException | InvalidStockUpdateException exception) {
            logger.error("Invalid stock update rejected without requeue: {}", exception, exception.getMessage());
            acknowledgment.acknowledge(AmqpAcknowledgment.Status.REJECT);
        } catch (ProductSkuNotFoundException exception) {
            logger.warn("Unknown product SKU; stock update rejected without requeue: {}", exception.getMessage());
            acknowledgment.acknowledge(AmqpAcknowledgment.Status.REJECT);
        }
    }

    private String Errors(Set<ConstraintViolation<StockUpdateRequest>> violations) {
        return violations.stream()
                .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
    }
}
