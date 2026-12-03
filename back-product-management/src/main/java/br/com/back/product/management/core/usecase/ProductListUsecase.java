package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.model.ProductPage;
import br.com.back.product.management.port.input.ProductListInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;

public class ProductListUsecase implements ProductListInputPort {

    private final ProductRepositoryOutputPort repository;
    private final LoggerOutputPort logger;

    public ProductListUsecase(ProductRepositoryOutputPort repository, LoggerOutputPort logger) {
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public ProductPage listProducts(int page, int size) {
        logger.info("Listing products on page {} with size {}", page, size);
        ProductPage products = repository.findAll(page, size);
        if (products.totalElements() == 0) {
            throw new ProductNotFoundException("Products not found.");
        }
        return products;
    }
}
