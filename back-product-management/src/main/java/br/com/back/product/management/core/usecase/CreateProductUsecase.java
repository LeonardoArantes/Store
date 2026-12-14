package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.port.input.ProductManagementInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;

public class CreateProductUsecase implements ProductManagementInputPort {

    private final ProductRepositoryOutputPort repository;
    private final LoggerOutputPort logger;

    public CreateProductUsecase(ProductRepositoryOutputPort repository, LoggerOutputPort logger) {
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public void createProduct(Product product) {
        logger.info(String.format("Creating product %s", product.getName()));
        repository.save(product);
    }

}
