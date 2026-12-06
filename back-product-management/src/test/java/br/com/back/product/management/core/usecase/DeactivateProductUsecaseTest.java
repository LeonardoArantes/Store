package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.exception.ProductAlreadyInRequestedStateException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.factory.ProductFactory;
import br.com.back.product.management.core.model.ProductStatusUpdate;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class DeactivateProductUsecaseTest {

    @Mock
    private ProductRepositoryOutputPort repository;
    @Mock
    private LoggerOutputPort logger;

    private DeactivateProductUsecase usecase;

    @BeforeEach
    void setUp() {
        usecase = new DeactivateProductUsecase(repository, logger);
    }

    @Test
    void deactivatesActiveProduct() {
        var product = ProductFactory.toProduct(ProductFactory.createValidProductRequest());
        given(repository.updateActiveStatus(product.getSKU(), false))
                .willReturn(new ProductStatusUpdate(productWithStatus(product, false), true));

        var result = usecase.deactivateProduct(product.getSKU(), false);

        assertFalse(result.isActive());
        then(repository).should().updateActiveStatus(product.getSKU(), false);
    }

    @Test
    void reactivatesDiscontinuedProduct() {
        var product = ProductFactory.toProduct(ProductFactory.createValidProductRequest());
        given(repository.updateActiveStatus(product.getSKU(), true))
                .willReturn(new ProductStatusUpdate(product, true));

        var result = usecase.deactivateProduct(product.getSKU(), true);

        assertTrue(result.isActive());
        then(repository).should().updateActiveStatus(product.getSKU(), true);
    }

    @Test
    void rejectsUnknownSku() {
        given(repository.updateActiveStatus("unknown", false))
                .willThrow(new ProductNotFoundException("The product was not found"));

        assertThrows(ProductNotFoundException.class, () -> usecase.deactivateProduct("unknown", false));
        then(repository).should().updateActiveStatus("unknown", false);
    }

    @Test
    void rejectsRepeatedDiscontinuation() {
        var product = ProductFactory.toProduct(ProductFactory.createValidProductRequest());
        given(repository.updateActiveStatus(product.getSKU(), false))
                .willReturn(new ProductStatusUpdate(productWithStatus(product, false), false));

        var exception = assertThrows(ProductAlreadyInRequestedStateException.class,
                () -> usecase.deactivateProduct(product.getSKU(), false));

        assertEquals("The product is already discontinued", exception.getMessage());
        then(repository).should().updateActiveStatus(product.getSKU(), false);
    }

    @Test
    void rejectsRepeatedActivation() {
        var product = ProductFactory.toProduct(ProductFactory.createValidProductRequest());
        given(repository.updateActiveStatus(product.getSKU(), true))
                .willReturn(new ProductStatusUpdate(product, false));

        var exception = assertThrows(ProductAlreadyInRequestedStateException.class,
                () -> usecase.deactivateProduct(product.getSKU(), true));

        assertEquals("The product is already active", exception.getMessage());
        then(repository).should().updateActiveStatus(product.getSKU(), true);
    }

    private br.com.back.product.management.core.model.Product productWithStatus(
            br.com.back.product.management.core.model.Product product, boolean isActive) {
        product.setActive(isActive);
        return product;
    }
}
