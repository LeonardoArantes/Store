package br.com.back.stock.management.adapter.output.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock")
public class StockEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String sku;

    @Column(nullable = false, columnDefinition = "text")
    private String batch;

    @Column(name = "amount_stock", nullable = false)
    private Integer amountStock;

    @Column(name = "unit_value", nullable = false, columnDefinition = "numeric")
    private BigDecimal unitValue;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;
}
