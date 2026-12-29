package br.com.back.order.management.adapter.output.repository;

import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.exception.StockMessagePublicationException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.core.usecase.ProcessOrderEventUsecase;
import br.com.back.order.management.core.validation.Validation;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.amqp.rabbitmq.host=localhost",
        "spring.amqp.rabbitmq.port=5672",
        "spring.amqp.rabbitmq.username=test",
        "spring.amqp.rabbitmq.password=test",
        "stock.update.queue=stock-update-test",
        "spring.flyway.baseline-on-migrate=true",
        "spring.flyway.baseline-version=0"
})
@Testcontainers(disabledWithoutDocker = true)
class OrderRepositoryPostgreSqlIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("order_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("order-test-products.sql");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private OrderRepositoryAdapter adapter;
    @Autowired
    private OrderJpaRepository repository;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private Validation validation;

    @BeforeEach
    void clearOrders() {
        jdbc.update("DELETE FROM order_items");
        jdbc.update("DELETE FROM order_table");
    }

    @Test
    void flywaySchemaPersistsAndReloadsOrderAndItems() {
        jdbc.update("INSERT INTO products (sku) VALUES (?) ON CONFLICT (sku) DO NOTHING", "SKU-1");
        PurchaseOrder order = new PurchaseOrder(null, "supplier", "integration-key", LocalDate.now(),
                LocalDateTime.now(), OrderStatus.ORDER_ISSUED, new BigDecimal("15.00"),
                List.of(new OrderItem("SKU-1", 3, new BigDecimal("5.00"))));

        PurchaseOrder saved = adapter.save(order);
        PurchaseOrder loaded = adapter.findById(saved.id()).orElseThrow();

        assertEquals(OrderStatus.ORDER_ISSUED, loaded.status());
        assertEquals(new BigDecimal("15.00"), loaded.orderValue());
        assertEquals(1, loaded.items().size());
        assertEquals("SKU-1", loaded.items().getFirst().sku());
        assertEquals(saved.id(), adapter.findByIdempotencyKey("integration-key").orElseThrow().id());

        PurchaseOrder changed = new PurchaseOrder(saved.id(), saved.supplier(), saved.idempotencyKey(), saved.orderDate(),
                LocalDateTime.now(), OrderStatus.ORDER_CANCELED, saved.orderValue(), saved.items());
        assertEquals(OrderStatus.ORDER_CANCELED, adapter.save(changed).status());
        assertEquals(OrderStatus.ORDER_CANCELED, adapter.findById(saved.id()).orElseThrow().status());
    }

    @Test
    void transactionRollbackRemovesOrderAndItems() {
        jdbc.update("INSERT INTO products (sku) VALUES (?) ON CONFLICT (sku) DO NOTHING", "SKU-1");
        assertThrows(IllegalStateException.class, () -> transactionTemplate.executeWithoutResult(status -> {
            adapter.save(new PurchaseOrder(null, "supplier", "rollback-key", LocalDate.now(), LocalDateTime.now(),
                    OrderStatus.ORDER_ISSUED, new BigDecimal("5.00"),
                    List.of(new OrderItem("SKU-1", 1, new BigDecimal("5.00")))));
            status.setRollbackOnly();
            throw new IllegalStateException("force rollback");
        }));

        assertTrue(repository.findByIdempotencyKey("rollback-key").isEmpty());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM order_items", Integer.class));
    }

    @Test
    void failedFinalizePublicationRollsBackStatusChange() {
        jdbc.update("INSERT INTO products (sku) VALUES (?) ON CONFLICT (sku) DO NOTHING", "SKU-1");
        PurchaseOrder waiting = adapter.save(new PurchaseOrder(null, "supplier", "finalize-key", LocalDate.now(),
                LocalDateTime.now(), OrderStatus.ORDER_WAITING_PAYMENT, new BigDecimal("5.00"),
                List.of(new OrderItem("SKU-1", 1, new BigDecimal("5.00")))));
        StockMessagePublisherOutputPort failingPublisher = item -> {
            throw new StockMessagePublicationException(new IllegalStateException("broker unavailable"));
        };
        OrderLoggerOutputPort logger = new OrderLoggerOutputPort() {
            @Override public void info(String message, Object... arguments) { }
            @Override public void warn(String message, Object... arguments) { }
            @Override public void error(String message, Object... arguments) { }
        };
        ProcessOrderEventUsecase usecase = new ProcessOrderEventUsecase(adapter, failingPublisher, logger, validation);

        assertThrows(StockMessagePublicationException.class, () -> transactionTemplate.execute(status ->
                usecase.process(new OrderEvent(OrderEventType.ORDER_FINALIZED, waiting.id(), null, null, null))));

        assertEquals(OrderStatus.ORDER_WAITING_PAYMENT, adapter.findById(waiting.id()).orElseThrow().status());
    }
}
