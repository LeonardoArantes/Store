package br.com.back.stock.management.adapter.output.repository;

import br.com.back.stock.management.core.exception.ProductSkuNotFoundException;
import br.com.back.stock.management.core.model.StockUpdate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@DisplayName("StockAdapter PostgreSQL integration")
class StockAdapterPostgreSqlIntegrationTest {
    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("stock_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("product-schema.sql");

    @Container
    private static final GenericContainer<?> RABBITMQ = new GenericContainer<>(DockerImageName.parse("rabbitmq:4-management"))
            .withEnv("RABBITMQ_DEFAULT_USER", "test")
            .withEnv("RABBITMQ_DEFAULT_PASS", "test")
            .withExposedPorts(5672);

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
        registry.add("RABBITMQ_HOST", RABBITMQ::getHost);
        registry.add("RABBITMQ_PORT", () -> RABBITMQ.getMappedPort(5672));
        registry.add("RABBITMQ_USERNAME", () -> "test");
        registry.add("RABBITMQ_PASSWORD", () -> "test");
        registry.add("STOCK_UPDATE", () -> "stock-update-test");
    }

    @Autowired
    private StockAdapter stockAdapter;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void prepareDatabase() {
        jdbcTemplate.update("DELETE FROM processed_stock_messages");
        jdbcTemplate.update("DELETE FROM stock");
        jdbcTemplate.update("DELETE FROM products");
        jdbcTemplate.update("INSERT INTO products (sku) VALUES (?)", "ABC123");
    }

    @Test
    void insertsFirstBatchWithDateAndValues() {
        boolean applied = stockAdapter.upsert(update("M1", "ABC123", "L001", 10, "12.80"));

        assertTrue(applied);
        assertEquals(1, countStockRows());
        assertEquals(10, amountFor("ABC123", "L001"));
        assertEquals(new BigDecimal("12.80"), unitValueFor("ABC123", "L001"));
        assertNotNull(dateFor("ABC123", "L001"));
    }

    @Test
    void addsToExistingBatchAndUpdatesDateWithoutChangingUnitValue() {
        stockAdapter.upsert(update("M1", "ABC123", "L001", 10, "12.80"));
        jdbcTemplate.update("UPDATE stock SET date = TIMESTAMP '2000-01-01 00:00:00' WHERE sku = ? AND batch = ?",
                "ABC123", "L001");
        LocalDateTime previousDate = dateFor("ABC123", "L001");

        stockAdapter.upsert(update("M2", "ABC123", "L001", 5, "15.00"));

        assertEquals(1, countStockRows());
        assertEquals(15, amountFor("ABC123", "L001"));
        assertEquals(new BigDecimal("12.80"), unitValueFor("ABC123", "L001"));
        assertTrue(dateFor("ABC123", "L001").isAfter(previousDate));
    }

    @Test
    void insertsAnotherRowForANewBatch() {
        stockAdapter.upsert(update("M1", "ABC123", "L001", 10, "12.80"));

        stockAdapter.upsert(update("M2", "ABC123", "L002", 5, "13.50"));

        assertEquals(2, countStockRows());
        assertEquals(10, amountFor("ABC123", "L001"));
        assertEquals(5, amountFor("ABC123", "L002"));
    }

    @Test
    void ignoresRedeliveryWithoutChangingQuantityOrDate() {
        stockAdapter.upsert(update("M1", "ABC123", "L001", 10, "12.80"));
        LocalDateTime beforeRedelivery = dateFor("ABC123", "L001");

        boolean applied = stockAdapter.upsert(update("M1", "ABC123", "L001", 10, "12.80"));

        assertFalse(applied);
        assertEquals(10, amountFor("ABC123", "L001"));
        assertEquals(beforeRedelivery, dateFor("ABC123", "L001"));
        assertEquals(1, countStockRows());
    }

    @Test
    void rejectsUnknownSkuWithoutPersistingMessage() {
        assertThrows(ProductSkuNotFoundException.class,
                () -> stockAdapter.upsert(update("M1", "XYZ999", "L001", 10, "12.80")));

        assertEquals(0, countStockRows());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM processed_stock_messages", Integer.class));
    }

    private int countStockRows() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM stock", Integer.class);
    }

    private int amountFor(String sku, String batch) {
        return jdbcTemplate.queryForObject(
                "SELECT amount_stock FROM stock WHERE sku = ? AND batch = ?", Integer.class, sku, batch);
    }

    private BigDecimal unitValueFor(String sku, String batch) {
        return jdbcTemplate.queryForObject(
                "SELECT unit_value FROM stock WHERE sku = ? AND batch = ?", BigDecimal.class, sku, batch);
    }

    private LocalDateTime dateFor(String sku, String batch) {
        return jdbcTemplate.queryForObject(
                "SELECT date FROM stock WHERE sku = ? AND batch = ?", LocalDateTime.class, sku, batch);
    }

    private StockUpdate update(String messageId, String sku, String batch, int amount, String unitValue) {
        return new StockUpdate(messageId, sku, batch, amount, new BigDecimal(unitValue));
    }
}
