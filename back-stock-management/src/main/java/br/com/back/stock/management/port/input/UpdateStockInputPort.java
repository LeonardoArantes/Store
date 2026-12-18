package br.com.back.stock.management.port.input;

import br.com.back.stock.management.core.model.StockUpdate;

public interface UpdateStockInputPort {
    void update(StockUpdate stockUpdate);
}
