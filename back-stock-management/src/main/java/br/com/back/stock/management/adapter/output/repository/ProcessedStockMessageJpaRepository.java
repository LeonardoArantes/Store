package br.com.back.stock.management.adapter.output.repository;

import br.com.back.stock.management.adapter.output.repository.entity.ProcessedStockMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedStockMessageJpaRepository extends JpaRepository<ProcessedStockMessageEntity, String> {
    @Modifying
    @Query(value = """
            INSERT INTO processed_stock_messages (message_id, processed_at)
            VALUES (:messageId, CURRENT_TIMESTAMP)
            ON CONFLICT (message_id) DO NOTHING
            """, nativeQuery = true)
    int registerIfNew(@Param("messageId") String messageId);
}
