package br.com.back.product.management.adapter.output.repository;


import br.com.back.product.management.adapter.output.mapper.ProductRepositoryMapper;
import br.com.back.product.management.adapter.output.repository.entity.ProductEntity;
import br.com.back.product.management.core.exception.DuplicateSkuException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static br.com.back.product.management.factory.ProductFactory.createValidProductRequest;
import static br.com.back.product.management.factory.ProductFactory.toProduct;
import static br.com.back.product.management.factory.ProductFactory.toProductEntity;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductAdapter")
public class ProductAdapterTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private ProductRepositoryMapper mapper;

    @Mock
    private LoggerOutputPort logger;

    private ProductAdapter productAdapter;

    @BeforeEach
    public void setUp() {
        productAdapter = new ProductAdapter(repository, mapper, logger);
    }

    @Nested
    @DisplayName("Save Product")
    class SaveProduct {

        @Test
        @DisplayName("Should Save Product")
        public void shouldSaveProduct() {
            var product = toProduct(createValidProductRequest());
            var entity = toProductEntity(product);

            given(mapper.toEntity(product)).willReturn(entity);
            given(repository.save(any())).willReturn(entity);

            productAdapter.save(product);

            then(repository).should().save(entity);
        }

        @Test
        @DisplayName("Should Throw DuplicateSkuException")
        public void shouldThrowDuplicateSkuException() {
            var product = toProduct(createValidProductRequest());
            var entity = toProductEntity(product);
            given(mapper.toEntity(any(Product.class))).willReturn(new ProductEntity());
            willThrow(new DataIntegrityViolationException(entity.getSku()))
                    .given(repository).save(any(ProductEntity.class));

            assertThrows(DuplicateSkuException.class,
                    () -> productAdapter.save(product));
        }
    }

    @Test
    @DisplayName("Should update product fields without changing active status")
    void shouldUpdateExistingProduct() {
        var product = toProduct(createValidProductRequest());
        var entity = toProductEntity(product);
        entity.setActive(false);
        given(repository.findBySku(product.getSKU())).willReturn(Optional.of(entity));
        given(repository.save(entity)).willReturn(entity);

        productAdapter.update(product);

        assertFalse(entity.isActive());
        then(repository).should().save(entity);
    }

    @Test
    @DisplayName("Should not insert a missing product during update")
    void shouldNotInsertMissingProduct() {
        var product = toProduct(createValidProductRequest());
        given(repository.findBySku(product.getSKU())).willReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productAdapter.update(product));
        then(repository).should(never()).save(any(ProductEntity.class));
    }

    @Test
    @DisplayName("Should find products using the requested page")
    void shouldFindProductsWithPagination() {
        var product = toProduct(createValidProductRequest());
        var entity = toProductEntity(product);
        var pageable = PageRequest.of(0, 10);
        given(repository.findAll(pageable)).willReturn(new PageImpl<>(java.util.List.of(entity), pageable, 25));
        given(mapper.toDomain(entity)).willReturn(product);

        var result = productAdapter.findAll(1, 10);

        assertEquals(java.util.List.of(product), result.data());
        assertEquals(1, result.page());
        assertEquals(10, result.size());
        assertEquals(25, result.totalElements());
        assertEquals(3, result.totalPages());
        then(repository).should().findAll(eq(pageable));
    }

    @Test
    @DisplayName("Should update and return product active status")
    void shouldUpdateActiveStatus() {
        var product = toProduct(createValidProductRequest());
        product.setActive(false);
        var entity = toProductEntity(product);
        given(repository.updateActiveStatusIfDifferent(product.getSKU(), false)).willReturn(1);
        given(repository.findBySku(product.getSKU())).willReturn(Optional.of(entity));
        given(mapper.toDomain(entity)).willReturn(product);

        var result = productAdapter.updateActiveStatus(product.getSKU(), false);

        assertFalse(entity.isActive());
        assertEquals(product, result.product());
        assertTrue(result.changed());
        then(repository).should().updateActiveStatusIfDifferent(product.getSKU(), false);
    }

    @Test
    @DisplayName("Should fail to update active status when product no longer exists")
    void shouldFailToUpdateMissingProduct() {
        var product = toProduct(createValidProductRequest());
        given(repository.updateActiveStatusIfDifferent(product.getSKU(), false)).willReturn(0);
        given(repository.findBySku(product.getSKU())).willReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productAdapter.updateActiveStatus(product.getSKU(), false));
        then(repository).should().updateActiveStatusIfDifferent(product.getSKU(), false);
    }

    @Test
    @DisplayName("Should indicate when the requested status was already set")
    void shouldIndicateUnchangedStatus() {
        var product = toProduct(createValidProductRequest());
        var entity = toProductEntity(product);
        given(repository.updateActiveStatusIfDifferent(product.getSKU(), true)).willReturn(0);
        given(repository.findBySku(product.getSKU())).willReturn(Optional.of(entity));
        given(mapper.toDomain(entity)).willReturn(product);

        var result = productAdapter.updateActiveStatus(product.getSKU(), true);

        assertFalse(result.changed());
        assertEquals(product, result.product());
    }
}
