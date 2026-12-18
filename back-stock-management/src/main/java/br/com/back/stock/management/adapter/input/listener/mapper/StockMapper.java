package br.com.back.stock.management.adapter.input.listener.mapper;

import br.com.back.stock.management.adapter.input.listener.dto.request.StockUpdateRequest;
import br.com.back.stock.management.core.model.StockUpdate;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {

    public StockUpdate toModel(StockUpdateRequest request) {
        return new StockUpdate(
                request.messageId(),
                request.sku(),
                request.batch(),
                request.amountStock(),
                request.unitValue());
    }

}
