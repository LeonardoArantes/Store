package br.com.back.stock.management.adapter.output.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_stock_messages")
public class ProcessedStockMessageEntity {
    @Id
    @Column(name = "message_id", nullable = false, columnDefinition = "text")
    private String messageId;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;
}
