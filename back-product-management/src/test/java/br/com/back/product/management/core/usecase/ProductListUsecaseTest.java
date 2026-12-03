package br.com.back.product.management.core.usecase;

import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.model.ProductPage;
import br.com.back.product.management.factory.ProductFactory;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class ProductListUsecaseTest {

    @Mock
    private ProductRepositoryOutputPort repository;

    @Mock
    private LoggerOutputPort logger;

    private ProductListUsecase usecase;

    @BeforeEach
    void setUp() {
        usecase = new ProductListUsecase(repository, logger);
    }

    @Test
    void returnsProductsWithPaginationMetadata() {
        var product = ProductFactory.toProduct(ProductFactory.createValidProductRequest());
        var expected = new ProductPage(List.of(product), 1, 10, 25, 3);
        given(repository.findAll(1, 10)).willReturn(expected);

        var result = usecase.listProducts(1, 10);

        assertEquals(expected, result);
        then(repository).should().findAll(1, 10);
    }

    @Test
    void throwsProductNotFoundWhenThereAreNoProducts() {
        given(repository.findAll(1, 10)).willReturn(new ProductPage(List.of(), 1, 10, 0, 0));

        var exception = assertThrows(ProductNotFoundException.class, () -> usecase.listProducts(1, 10));

        assertEquals("Products not found.", exception.getMessage());
    }
}
