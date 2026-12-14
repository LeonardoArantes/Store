package br.com.back.product.management.adapter.output.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@NoArgsConstructor
@Data
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 50)
    String sku;

    @Column(nullable = false, length = 150)
    String name;

    String description;

    String category;

    String brand;

    @Column(name = "bar_code", length = 50)
    String barCode;

    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    BigDecimal costPrice;

    @Column(name = "sell_price", nullable = false, precision = 12, scale = 2)
    BigDecimal sellPrice;

    @Column(name = "weight", nullable = false, precision = 38, scale = 3)
    BigDecimal weight;

    @Column(name = "is_active", nullable = false)
    boolean isActive = true;


    public ProductEntity(
         String sku,
         String name,
         String description,
         String category,
         String brand,
         String barCode,
         BigDecimal costPrice,
         BigDecimal sellPrice,
         BigDecimal weight) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.category = category;
        this.brand = brand;
        this.barCode = barCode;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.weight = weight;
    }
}
