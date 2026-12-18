package br.com.back.stock.management.adapter.output.repository;

import br.com.back.stock.management.adapter.output.repository.entity.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface StockJpaRepository extends JpaRepository<StockEntity, Long> {
    @Query(value = "SELECT EXISTS (SELECT 1 FROM products WHERE sku = :sku)", nativeQuery = true)
    boolean productExists(@Param("sku") String sku);

    @Modifying
    @Query(value = """
            INSERT INTO stock (sku, batch, amount_stock, unit_value, date)
            VALUES (:sku, :batch, :amountStock, :unitValue, CURRENT_TIMESTAMP)
            ON CONFLICT (sku, batch) DO UPDATE
            SET amount_stock = stock.amount_stock + EXCLUDED.amount_stock,
                date = CURRENT_TIMESTAMP
            """, nativeQuery = true)
    int addStock(
            @Param("sku") String sku,
            @Param("batch") String batch,
            @Param("amountStock") Integer amountStock,
            @Param("unitValue") BigDecimal unitValue);
}
