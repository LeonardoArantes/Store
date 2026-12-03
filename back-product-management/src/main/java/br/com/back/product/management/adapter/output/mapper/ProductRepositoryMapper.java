package br.com.back.product.management.adapter.output.mapper;

import br.com.back.product.management.adapter.output.repository.entity.ProductEntity;
import br.com.back.product.management.core.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductRepositoryMapper {

    public Product toDomain(ProductEntity entity) {
        return new Product.Builder()
                .SKU(entity.getSku())
                .name(entity.getName())
                .description(entity.getDescription())
                .categoria(entity.getCategory())
                .brand(entity.getBrand())
                .barCode(entity.getBarCode())
                .costPrice(entity.getCostPrice())
                .sellPrice(entity.getSellPrice())
                .weight(entity.getWeight())
                .build();
    }

    public ProductEntity toEntity(Product product) {
        return new ProductEntity(
                product.getSKU(),
                product.getName(),
                product.getDescription(),
                product.getCategoria(),
                product.getBrand(),
                product.getBarCode(),
                product.getCostPrice(),
                product.getSellPrice(),
                product.getWeight()
        );
    }

}
