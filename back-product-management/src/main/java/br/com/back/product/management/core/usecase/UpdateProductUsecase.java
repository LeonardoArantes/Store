package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.port.input.UpdateProductInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;

public class UpdateProductUsecase implements UpdateProductInputPort {

    private final ProductRepositoryOutputPort repository;
    private final LoggerOutputPort logger;

    public UpdateProductUsecase(ProductRepositoryOutputPort repository, LoggerOutputPort logger) {
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public void updateProduct(Product product) {
        logger.info("Updating product with SKU {}", product.getSKU());
        repository.update(product);
    }
}
