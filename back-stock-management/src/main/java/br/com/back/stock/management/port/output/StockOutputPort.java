package br.com.back.stock.management.port.output;

import br.com.back.stock.management.core.model.StockUpdate;

public interface StockOutputPort {
    /** @return true when the message was applied, false when it was already processed. */
    boolean upsert(StockUpdate stockUpdate);
}
