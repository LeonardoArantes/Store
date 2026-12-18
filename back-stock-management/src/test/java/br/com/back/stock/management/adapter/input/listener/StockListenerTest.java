package br.com.back.stock.management.adapter.input.listener;

import br.com.back.stock.management.adapter.input.listener.dto.request.StockUpdateRequest;
import br.com.back.stock.management.adapter.input.listener.mapper.StockMapper;
import br.com.back.stock.management.core.exception.ProductSkuNotFoundException;
import br.com.back.stock.management.core.model.StockUpdate;
import br.com.back.stock.management.port.input.UpdateStockInputPort;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.amqp.core.AmqpAcknowledgment;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;

class StockListenerTest {
    private final ValidationHolder validation = new ValidationHolder();
    private UpdateStockInputPort inputPort;
    private AmqpAcknowledgment acknowledgment;
    private StockListener listener;
    private StockLoggerOutputPort logger;
    private StockMapper mapper;

    @BeforeEach
    void setUp() {
        inputPort = mock(UpdateStockInputPort.class);
        acknowledgment = mock(AmqpAcknowledgment.class);
        logger = mock(StockLoggerOutputPort.class);
        mapper = mock(StockMapper.class);
        listener = new StockListener(new ObjectMapper(), validation.validator, inputPort, logger, mapper);
    }

    @AfterEach
    void closeValidator() {
        validation.close();
    }

    @Test
    void validMessageIsPassedToUsecaseAndAcknowledged() {
        listener.receive("""
                {"messageId":"M1","sku":"ABC123","batch":"L001","amountStock":10,"unitValue":12.80}
                """, acknowledgment);

        verify(inputPort).update(
                mapper.toModel(
                        new StockUpdateRequest(
                                "M1", "ABC123", "L001", 10, new BigDecimal("12.80"))));
        verify(acknowledgment).acknowledge();
    }

    @Test
    void malformedJsonIsRejected() {
        listener.receive("not-json", acknowledgment);

        verify(inputPort, never()).update(org.mockito.ArgumentMatchers.any());
        verify(acknowledgment).acknowledge(AmqpAcknowledgment.Status.REJECT);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"messageId\":\"M1\",\"sku\":null,\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"SKU\":\"\",\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"SKU\":\"ABC\",\"batch\":null,\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"\",\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC*1\",\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"L1!\",\"amountStock\":1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"L1\",\"amountStock\":null,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"L1\",\"amountStock\":-1,\"unitValue\":1}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":null}",
            "{\"messageId\":\"M1\",\"sku\":\"ABC\",\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":-1}",
            "{\"messageId\":\"\",\"sku\":\"ABC\",\"batch\":\"L1\",\"amountStock\":1,\"unitValue\":1}"
    })
    void invalidMessageIsRejectedWithoutCallingUsecase(String payload) {
        listener.receive(payload, acknowledgment);

        verify(inputPort, never()).update(org.mockito.ArgumentMatchers.any());
        verify(acknowledgment).acknowledge(AmqpAcknowledgment.Status.REJECT);
    }

    @Test
    void nullJsonBodyIsRejected() {
        listener.receive("null", acknowledgment);

        verify(inputPort, never()).update(org.mockito.ArgumentMatchers.any());
        verify(acknowledgment).acknowledge(AmqpAcknowledgment.Status.REJECT);
    }

    @Test
    void unknownSkuIsRejected() {
        doThrow(new ProductSkuNotFoundException("XYZ999"))
                .when(inputPort).update(org.mockito.ArgumentMatchers.any());

        listener.receive("""
                {"messageId":"M1","sku":"XYZ999","batch":"L1","amountStock":1,"unitValue":1}
                """, acknowledgment);

        verify(acknowledgment).acknowledge(AmqpAcknowledgment.Status.REJECT);
    }

    @Test
    void persistenceFailureIsPropagatedWithoutAcknowledgment() {
        doThrow(new IllegalStateException("database"))
                .when(inputPort).update(org.mockito.ArgumentMatchers.any());

        assertThrows(IllegalStateException.class, () -> listener.receive("""
                {"messageId":"M1","sku":"ABC123","batch":"L001","amountStock":10,"unitValue":12.80}
                """, acknowledgment));

        verify(acknowledgment, never()).acknowledge();
        verify(acknowledgment, never()).acknowledge(org.mockito.ArgumentMatchers.any());
    }

    private static class ValidationHolder implements AutoCloseable {
        private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        private final Validator validator = factory.getValidator();

        @Override
        public void close() {
            factory.close();
        }
    }
}
