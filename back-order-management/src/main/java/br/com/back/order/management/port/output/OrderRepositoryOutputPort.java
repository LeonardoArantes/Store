package br.com.back.order.management.port.output;

import br.com.back.order.management.core.model.PurchaseOrder;

import java.util.Optional;

public interface OrderRepositoryOutputPort {
    Optional<PurchaseOrder> findById(Long orderId);
    Optional<PurchaseOrder> findByIdempotencyKey(String idempotencyKey);
    PurchaseOrder save(PurchaseOrder order);
}
