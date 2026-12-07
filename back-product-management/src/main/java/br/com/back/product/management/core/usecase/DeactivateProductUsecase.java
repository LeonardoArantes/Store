package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.exception.ProductAlreadyInRequestedStateException;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.port.input.DeactivateProductInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;

public class DeactivateProductUsecase implements DeactivateProductInputPort {

    private final ProductRepositoryOutputPort repository;
    private final LoggerOutputPort logger;

    public DeactivateProductUsecase(ProductRepositoryOutputPort repository, LoggerOutputPort logger) {
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public Product deactivateProduct(String sku, boolean isActive) {
        var statusUpdate = repository.updateActiveStatus(sku, isActive);
        if (!statusUpdate.changed()) {
            throw new ProductAlreadyInRequestedStateException(isActive);
        }

        logger.info("Updating active status for product {} to {}", sku, isActive);
        return statusUpdate.product();
    }
}
