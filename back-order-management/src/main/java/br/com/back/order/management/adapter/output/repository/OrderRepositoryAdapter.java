package br.com.back.order.management.adapter.output.repository;

import br.com.back.order.management.adapter.output.mapper.OrderRepositoryMapper;
import br.com.back.order.management.core.model.PurchaseOrder;
import br.com.back.order.management.port.output.OrderRepositoryOutputPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class OrderRepositoryAdapter implements OrderRepositoryOutputPort {
    private final OrderJpaRepository repository;
    private final OrderRepositoryMapper mapper;

    public OrderRepositoryAdapter(OrderJpaRepository repository, OrderRepositoryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> findById(Long orderId) {
        return repository.findById(orderId).map(mapper::toModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> findByIdempotencyKey(String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey).map(mapper::toModel);
    }

    @Override
    @Transactional
    public PurchaseOrder save(PurchaseOrder order) {
        var entity = order.id() == null
                ? mapper.toNewEntity(order)
                : repository.findById(order.id()).orElseThrow();
        if (order.id() != null) {
            mapper.update(entity, order);
        }
        return mapper.toModel(repository.saveAndFlush(entity));
    }
}
