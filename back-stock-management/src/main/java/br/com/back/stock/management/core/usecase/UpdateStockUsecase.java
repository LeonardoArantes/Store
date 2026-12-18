package br.com.back.stock.management.core.usecase;

import br.com.back.stock.management.core.model.StockUpdate;
import br.com.back.stock.management.port.input.UpdateStockInputPort;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import br.com.back.stock.management.port.output.StockOutputPort;
public class UpdateStockUsecase implements UpdateStockInputPort {
    private final StockOutputPort stockOutputPort;
    private final StockLoggerOutputPort logger;

    public UpdateStockUsecase(StockOutputPort stockOutputPort, StockLoggerOutputPort logger) {
        this.stockOutputPort = stockOutputPort;
        this.logger = logger;
    }

    @Override
    public void update(StockUpdate stockUpdate) {
        logger.info("Applying stock update messageId={} sku={} batch={}",
                stockUpdate.messageId(), stockUpdate.sku(), stockUpdate.batch());
        boolean applied = stockOutputPort.upsert(stockUpdate);
        if (!applied) {
            logger.info("Duplicate stock update ignored messageId={}", stockUpdate.messageId());
        }
    }
}
