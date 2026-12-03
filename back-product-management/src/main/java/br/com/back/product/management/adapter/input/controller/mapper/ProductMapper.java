package br.com.back.product.management.adapter.input.controller.mapper;

import br.com.back.product.management.adapter.input.controller.dto.request.ProductRequest;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductItemResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductListResponse;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.core.model.ProductPage;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toDomain(ProductRequest productRequest) {
        return new Product.Builder()
                .SKU(productRequest.sku())
                .name(productRequest.name())
                .description(productRequest.description())
                .categoria(productRequest.category())
                .brand(productRequest.brand())
                .barCode(productRequest.barCode())
                .costPrice(productRequest.costPrice())
                .sellPrice(productRequest.sellPrice())
                .weight(productRequest.weight())
                .build();

    }

    public ProductListResponse toListResponse(ProductPage productPage) {
        var data = productPage.data().stream()
                .map(product -> new ProductItemResponse(product.getSKU(), product.getName(),
                        product.getDescription(), product.getCategoria(), product.getBrand(),
                        product.getBarCode(), product.getCostPrice(), product.getSellPrice(),
                        product.getWeight()))
                .toList();
        return new ProductListResponse(data, productPage.page(), productPage.size(),
                productPage.totalElements(), productPage.totalPages());
    }
}
