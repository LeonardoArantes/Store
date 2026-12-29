package br.com.back.order.management.core.usecase;

import br.com.back.order.management.core.exception.InvalidOrderEventException;
import br.com.back.order.management.core.exception.InvalidOrderTransitionException;
import br.com.back.order.management.core.exception.OrderNotFoundException;
import br.com.back.order.management.core.exception.ReceivedItemsMismatchException;
import br.com.back.order.management.core.model.OrderEvent;
import br.com.back.order.management.core.model.OrderEventResult;
import br.com.back.order.management.core.model.OrderEventType;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.model.OrderStatus;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.core.validation.Validation;
import br.com.back.order.management.port.output.OrderLoggerOutputPort;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import br.com.back.order.management.port.output.StockMessagePublisherOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ProcessOrderEventUsecaseTest {
    private OrderRepositoryOutputPort repository;
    private StockMessagePublisherOutputPort publisher;
    private OrderLoggerOutputPort logger;
    private ProcessOrderEventUsecase usecase;
    private Validation validation;

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepositoryOutputPort.class);
        publisher = mock(StockMessagePublisherOutputPort.class);
        logger = mock(OrderLoggerOutputPort.class);
        validation = new Validation();
        usecase = new ProcessOrderEventUsecase(repository, publisher, logger, validation);
        when(repository.save(any())).thenAnswer(invocation -> {
            PurchaseOrder order = invocation.getArgument(0);
            return order.id() == null ? new PurchaseOrder(17L, order.supplier(), order.idempotencyKey(),
                    order.orderDate(), order.updateDate(), order.status(), order.orderValue(), order.items()) : order;
        });
    }

    @Test
    void issuesOrderAndCalculatesValue() {
        OrderEventResult result = usecase.process(event(OrderEventType.ORDER_ISSUED, null, "supplier", "key-1",
                List.of(item("SKU-1", 3, "10.50"))));
        assertEquals(17L, result.orderId());
        assertEquals(OrderStatus.ORDER_ISSUED, result.status());
        assertEquals(new BigDecimal("31.50"), result.orderValue());
        verify(repository).save(any(PurchaseOrder.class));
        verifyNoInteractions(publisher);
    }

    @Test
    void repeatedIdempotencyKeyReturnsExistingOrderWithoutSaving() {
        PurchaseOrder existing = order(OrderStatus.ORDER_ISSUED, List.of(item("SKU-1", 3, "10.50")));
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));
        OrderEventResult result = usecase.process(event(OrderEventType.ORDER_ISSUED, null, "supplier", "key-1",
                List.of(item("SKU-2", 1, "4.00"))));
        assertEquals(existing.id(), result.orderId());
        assertEquals(existing.orderValue(), result.orderValue());
        verify(repository, never()).save(any());
    }

    @Test
    void receivedSmallerQuantityApprovesAndRecalculatesValue() {
        PurchaseOrder order = order(OrderStatus.ORDER_ISSUED, List.of(item("SKU-1", 4, "5.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        OrderEventResult result = usecase.process(event(OrderEventType.ORDER_RECEIVED, 17L, null, null,
                List.of(item("SKU-1", 2, null))));
        assertEquals(OrderStatus.ORDER_APPROVED_LESS_ITEMS, result.status());
        assertEquals(new BigDecimal("10.00"), result.orderValue());
        assertEquals(2, order.items().getFirst().quantity());
        verify(repository).save(order);
    }

    @Test
    void receivedMatchingOrGreaterQuantityApprovesUsingOrderedAmount() {
        PurchaseOrder order = order(OrderStatus.ORDER_ISSUED, List.of(item("SKU-1", 4, "5.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        OrderEventResult result = usecase.process(event(OrderEventType.ORDER_RECEIVED, 17L, null, null,
                List.of(item("SKU-1", 8, null))));
        assertEquals(OrderStatus.ORDER_APPROVED, result.status());
        assertEquals(4, order.items().getFirst().quantity());
        assertEquals(new BigDecimal("20.00"), result.orderValue());
    }

    @Test
    void receivedSkuMismatchDoesNotSaveOrder() {
        when(repository.findById(17L)).thenReturn(Optional.of(order(OrderStatus.ORDER_ISSUED,
                List.of(item("SKU-1", 1, "5.00")))));
        assertThrows(ReceivedItemsMismatchException.class, () -> usecase.process(
                event(OrderEventType.ORDER_RECEIVED, 17L, null, null, List.of(item("SKU-2", 1, null)))));
        verify(repository, never()).save(any());
    }

    @Test
    void approvalCanMoveToWaitingPaymentAndThenFinalizePublishingEachItem() {
        PurchaseOrder order = order(OrderStatus.ORDER_APPROVED, List.of(item("SKU-1", 1, "5.00"), item("SKU-2", 2, "3.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        assertEquals(OrderStatus.ORDER_WAITING_PAYMENT, usecase.process(
                event(OrderEventType.ORDER_WAITING_PAYMENT, 17L, null, null, null)).status());
        assertEquals(OrderStatus.ORDER_FINALIZED, usecase.process(
                event(OrderEventType.ORDER_FINALIZED, 17L, null, null, null)).status());
        verify(publisher, times(2)).publish(any(OrderItem.class));
    }

    @Test
    void publisherFailureIsPropagatedAfterSavingFinalizedState() {
        PurchaseOrder order = order(OrderStatus.ORDER_WAITING_PAYMENT, List.of(item("SKU-1", 1, "5.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        doThrow(new RuntimeException("broker down")).when(publisher).publish(any());
        assertThrows(RuntimeException.class, () -> usecase.process(
                event(OrderEventType.ORDER_FINALIZED, 17L, null, null, null)));
        verify(repository).save(order);
        verify(publisher).publish(any());
    }

    @Test
    void repeatedOrInvalidTransitionsAreRejected() {
        PurchaseOrder order = order(OrderStatus.ORDER_WAITING_PAYMENT, List.of(item("SKU-1", 1, "5.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        assertThrows(InvalidOrderTransitionException.class, () -> usecase.process(
                event(OrderEventType.ORDER_WAITING_PAYMENT, 17L, null, null, null)));
        assertEquals(OrderStatus.ORDER_CANCELED, usecase.process(
                event(OrderEventType.ORDER_CANCELED, 17L, null, null, null)).status());
    }

    @Test
    void cancelIsAllowedBeforeFinalizationButRepeatedCancelIsRejected() {
        PurchaseOrder order = order(OrderStatus.ORDER_ISSUED, List.of(item("SKU-1", 1, "5.00")));
        when(repository.findById(17L)).thenReturn(Optional.of(order));
        assertEquals(OrderStatus.ORDER_CANCELED, usecase.process(
                event(OrderEventType.ORDER_CANCELED, 17L, null, null, null)).status());
        assertThrows(InvalidOrderTransitionException.class, () -> usecase.process(
                event(OrderEventType.ORDER_CANCELED, 17L, null, null, null)));
    }

    @Test
    void missingOrderAndRepeatedSkuAreRejected() {
        when(repository.findById(17L)).thenReturn(Optional.empty());
        assertThrows(OrderNotFoundException.class, () -> usecase.process(
                event(OrderEventType.ORDER_WAITING_PAYMENT, 17L, null, null, null)));
        assertThrows(InvalidOrderEventException.class, () -> usecase.process(
                event(OrderEventType.ORDER_ISSUED, null, "supplier", "key-2",
                        List.of(item("SKU-1", 1, "1.00"), item("SKU-1", 1, "1.00")))));
    }

    @Test
    void finalizedOrderCannotBeCanceled() {
        when(repository.findById(17L)).thenReturn(Optional.of(order(OrderStatus.ORDER_FINALIZED,
                List.of(item("SKU-1", 1, "5.00")))));
        assertThrows(InvalidOrderTransitionException.class, () -> usecase.process(
                event(OrderEventType.ORDER_CANCELED, 17L, null, null, null)));
        verify(repository, never()).save(any());
    }

    private static OrderEvent event(OrderEventType type, Long id, String supplier, String key, List<OrderItem> items) {
        return new OrderEvent(type, id, supplier, items, key);
    }

    private static OrderItem item(String sku, int quantity, String price) {
        return new OrderItem(sku, quantity, price == null ? null : new BigDecimal(price));
    }

    private static PurchaseOrder order(OrderStatus status, List<OrderItem> items) {
        BigDecimal value = items.stream().map(OrderItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PurchaseOrder(17L, "supplier", "key-1", LocalDate.now(), LocalDateTime.now(), status, value, items);
    }
}
