package br.com.back.stock.management.adapter.output.repository;

import br.com.back.stock.management.core.exception.ProductSkuNotFoundException;
import br.com.back.stock.management.core.model.StockUpdate;
import br.com.back.stock.management.port.output.StockLoggerOutputPort;
import br.com.back.stock.management.port.output.StockOutputPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class StockAdapter implements StockOutputPort {
    private final StockJpaRepository stockJpaRepository;
    private final ProcessedStockMessageJpaRepository processedMessages;
    private final StockLoggerOutputPort logger;

    public StockAdapter(
            StockJpaRepository stockJpaRepository,
            ProcessedStockMessageJpaRepository processedMessages,
            StockLoggerOutputPort logger) {
        this.stockJpaRepository = stockJpaRepository;
        this.processedMessages = processedMessages;
        this.logger = logger;
    }

    @Override
    @Transactional
    public boolean upsert(StockUpdate stockUpdate) {
        logger.info("Persisting stock update messageId={} sku={} batch={}",
                stockUpdate.messageId(), stockUpdate.sku(), stockUpdate.batch());
        if (!stockJpaRepository.productExists(stockUpdate.sku())) {
            throw new ProductSkuNotFoundException(stockUpdate.sku());
        }

        int registered = processedMessages.registerIfNew(stockUpdate.messageId());

        if (registered == 0) {
            logger.info("Duplicate messageId={} skipped by persistence", stockUpdate.messageId());
            return false;
        }

        stockJpaRepository.addStock(
                stockUpdate.sku(), stockUpdate.batch(), stockUpdate.amountStock(), stockUpdate.unitValue());
        logger.info("Stock update persisted messageId={} sku={} batch={}",
                stockUpdate.messageId(), stockUpdate.sku(), stockUpdate.batch());
        return true;
    }
}
