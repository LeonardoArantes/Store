package br.com.back.product.management.adapter.output.repository;

import br.com.back.product.management.core.exception.DuplicateSkuException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static br.com.back.product.management.factory.ProductFactory.createValidProductRequest;
import static br.com.back.product.management.factory.ProductFactory.toProduct;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Testcontainers
@DisplayName("ProductAdapter PostgreSQL integration")
class ProductAdapterPostgreSqlIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("products_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
    }

    @Autowired
    private ProductAdapter productAdapter;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("Persists a product in PostgreSQL")
    void shouldPersistProduct() {
        var product = toProduct(createValidProductRequest());

        productAdapter.save(product);

        var savedProduct = productRepository.findAll().getFirst();
        assertNotNull(savedProduct.getId());
        assertEquals(product.getSKU(), savedProduct.getSku());
        assertEquals(product.getName(), savedProduct.getName());
        assertEquals(product.getCostPrice(), savedProduct.getCostPrice());
        assertEquals(product.getSellPrice(), savedProduct.getSellPrice());
        assertTrue(savedProduct.isActive());
        assertEquals(1, productRepository.count());
    }

    @Test
    @DisplayName("Rejects a duplicate SKU through the PostgreSQL unique constraint")
    void shouldRejectDuplicateSku() {
        var product = toProduct(createValidProductRequest());
        productAdapter.save(product);

        assertThrows(DuplicateSkuException.class, () -> productAdapter.save(product));
        assertEquals(1, productRepository.count());
    }

    @Test
    @DisplayName("Returns a paginated product page from PostgreSQL")
    void shouldReturnPaginatedProducts() {
        for (int index = 1; index <= 3; index++) {
            var product = toProduct(createValidProductRequest());
            product.setSKU("PROD-PAGE-" + index);
            productAdapter.save(product);
        }

        var result = productAdapter.findAll(1, 2);

        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(3, result.totalElements());
        assertEquals(2, result.totalPages());
        assertEquals(2, result.data().size());
    }

    @Test
    @DisplayName("Updates a product active status in PostgreSQL")
    void shouldUpdateProductActiveStatus() {
        var product = toProduct(createValidProductRequest());
        productAdapter.save(product);
        var update = productAdapter.updateActiveStatus(product.getSKU(), false);
        var repeatedUpdate = productAdapter.updateActiveStatus(product.getSKU(), false);

        var persisted = productRepository.findBySku(product.getSKU()).orElseThrow();

        assertTrue(update.changed());
        assertFalse(repeatedUpdate.changed());
        assertFalse(persisted.isActive());
    }

    @Test
    @DisplayName("Updates product details without inserting or changing active status")
    void shouldUpdateProductDetails() {
        var product = toProduct(createValidProductRequest());
        productAdapter.save(product);
        productAdapter.updateActiveStatus(product.getSKU(), false);
        product.setName("Updated product name");
        product.setCostPrice(new java.math.BigDecimal("3300.00"));
        product.setWeight(new java.math.BigDecimal("2.100"));

        productAdapter.update(product);

        var persisted = productRepository.findBySku(product.getSKU()).orElseThrow();
        assertEquals("Updated product name", persisted.getName());
        assertEquals(new java.math.BigDecimal("3300.00"), persisted.getCostPrice());
        assertEquals(new java.math.BigDecimal("2.100"), persisted.getWeight());
        assertFalse(persisted.isActive());
        assertEquals(1, productRepository.count());
    }

    @Test
    @DisplayName("Does not create a product when updating an unknown SKU")
    void shouldNotInsertUnknownProductDuringUpdate() {
        var product = toProduct(createValidProductRequest());

        assertThrows(br.com.back.product.management.core.exception.ProductNotFoundException.class,
                () -> productAdapter.update(product));
        assertEquals(0, productRepository.count());
    }
}
