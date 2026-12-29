package br.com.back.order.management.adapter.output.repository;

import br.com.back.order.management.adapter.output.mapper.OrderRepositoryMapper;
import br.com.back.order.management.adapter.output.repository.entity.OrderEntity;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderRepositoryAdapterTest {
    @Test
    void savesNewOrderWithItems() {
        OrderJpaRepository repository = mock(OrderJpaRepository.class);
        when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var adapter = new OrderRepositoryAdapter(repository, new OrderRepositoryMapper());
        PurchaseOrder order = new PurchaseOrder(null, "supplier", "key-1", LocalDate.now(), LocalDateTime.now(),
                OrderStatus.ORDER_ISSUED, new BigDecimal("10.00"), List.of(new OrderItem("SKU-1", 2, new BigDecimal("5.00"))));
        PurchaseOrder saved = adapter.save(order);
        assertEquals(OrderStatus.ORDER_ISSUED, saved.status());
        assertEquals("SKU-1", saved.items().getFirst().sku());
        verify(repository).saveAndFlush(any(OrderEntity.class));
    }

    @Test
    void findsByIdempotencyKey() {
        OrderJpaRepository repository = mock(OrderJpaRepository.class);
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        var adapter = new OrderRepositoryAdapter(repository, new OrderRepositoryMapper());
        assertTrue(adapter.findByIdempotencyKey("key-1").isEmpty());
    }
}
