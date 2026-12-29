package br.com.back.order.management.adapter.output.mapper;

import br.com.back.order.management.adapter.output.repository.entity.OrderEntity;
import br.com.back.order.management.adapter.output.repository.entity.OrderItemEntity;
import br.com.back.order.management.core.model.OrderItem;
import br.com.back.order.management.core.model.PurchaseOrder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class OrderRepositoryMapper {
    public PurchaseOrder toModel(OrderEntity entity) {
        var items = entity.getItems().stream()
                .map(item -> new OrderItem(item.getSku(), item.getQuantity(), item.getUnitPrice()))
                .toList();
        return new PurchaseOrder(entity.getId(), entity.getSupplier(), entity.getIdempotencyKey(),
                entity.getOrderDate(), entity.getUpdateDate(), entity.getStatus(), entity.getOrderValue(), items);
    }

    public OrderEntity toNewEntity(PurchaseOrder order) {
        OrderEntity entity = OrderEntity.create();
        entity.setSupplier(order.supplier());
        entity.setIdempotencyKey(order.idempotencyKey());
        entity.setOrderDate(order.orderDate());
        update(entity, order);
        entity.setItems(new ArrayList<>());
        order.items().forEach(item -> entity.getItems().add(
                new OrderItemEntity(entity, item.sku(), item.quantity(), item.unitPrice())));
        return entity;
    }

    public void update(OrderEntity entity, PurchaseOrder order) {
        entity.setStatus(order.status());
        entity.setOrderValue(order.orderValue());
        entity.setUpdateDate(order.updateDate());
        for (OrderItemEntity persistedItem : entity.getItems()) {
            order.items().stream().filter(item -> item.sku().equals(persistedItem.getSku())).findFirst()
                    .ifPresent(item -> persistedItem.setQuantity(item.quantity()));
        }
    }
}
