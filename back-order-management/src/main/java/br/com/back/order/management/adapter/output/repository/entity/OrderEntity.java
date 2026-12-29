package br.com.back.order.management.adapter.output.repository.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import br.com.back.order.management.core.model.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "order_table", uniqueConstraints = @UniqueConstraint(name = "uk_order_idempotency_key", columnNames = "idempotency_key"))
@Data
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 255)
    private String supplier;
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 40)
    private OrderStatus status;
    @Column(name = "order_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal orderValue;
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;
    @Column(name = "update_date", nullable = false)
    private LocalDateTime updateDate;
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;
    @OneToMany(mappedBy = "order", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<OrderItemEntity> items = new ArrayList<>();

    protected OrderEntity() { }

    public static OrderEntity create() {
        return new OrderEntity();
    }

}
