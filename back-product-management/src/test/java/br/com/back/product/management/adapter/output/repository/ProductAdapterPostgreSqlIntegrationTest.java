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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
