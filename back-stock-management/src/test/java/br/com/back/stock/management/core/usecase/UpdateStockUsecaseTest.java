package br.com.back.stock.management.core.usecase;

import br.com.back.stock.management.core.model.StockUpdate;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import br.com.back.stock.management.port.output.StockOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateStockUsecaseTest {
    private StockOutputPort stockOutputPort;
    private StockLoggerOutputPort logger;
    private UpdateStockUsecase usecase;
    private StockUpdate update;

    @BeforeEach
    void setUp() {
        stockOutputPort = mock(StockOutputPort.class);
        logger = mock(StockLoggerOutputPort.class);
        usecase = new UpdateStockUsecase(stockOutputPort, logger);
        update = new StockUpdate("message-1", "ABC123", "L001", 10, new BigDecimal("12.80"));
    }

    @Test
    void delegatesNewMessageToRepository() {
        when(stockOutputPort.upsert(update)).thenReturn(true);

        usecase.update(update);

        verify(stockOutputPort).upsert(update);
        verify(logger).info("Applying stock update messageId={} sku={} batch={}",
                "message-1", "ABC123", "L001");
    }

    @Test
    void logsDuplicateMessageWithoutFailing() {
        when(stockOutputPort.upsert(update)).thenReturn(false);

        assertDoesNotThrow(() -> usecase.update(update));

        verify(logger).info("Duplicate stock update ignored messageId={}", "message-1");
    }
}
