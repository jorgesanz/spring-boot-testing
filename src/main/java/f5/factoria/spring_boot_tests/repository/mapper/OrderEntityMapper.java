package f5.factoria.spring_boot_tests.repository.mapper;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.entity.OrderItemEntity;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper de la capa repository: convierte entre entidades JPA y objetos de dominio Order.
 * Implementado como @Component por la referencia bidireccional Order ↔ OrderItem.
 */
@Component
public class OrderEntityMapper {

    private final ProductEntityMapper productMapper;

    public OrderEntityMapper(ProductEntityMapper productMapper) {
        this.productMapper = productMapper;
    }

    public Order toDomain(OrderEntity e) {
        Order order = new Order();
        order.setId(e.getId());
        order.setCustomerEmail(e.getCustomerEmail());
        order.setTotalAmount(e.getTotalAmount());
        order.setStatus(Order.OrderStatus.valueOf(e.getStatus().name()));
        order.setCreatedAt(e.getCreatedAt());
        order.setUpdatedAt(e.getUpdatedAt());

        List<OrderItem> items = new ArrayList<>();
        if (e.getItems() != null) {
            for (OrderItemEntity ie : e.getItems()) {
                Product product = productMapper.toDomain(ie.getProduct());
                items.add(new OrderItem(ie.getId(), product, ie.getQuantity(), ie.getUnitPrice()));
            }
        }
        order.setItems(items);
        return order;
    }

    public OrderEntity toEntity(Order o) {
        OrderEntity e = new OrderEntity();
        e.setId(o.getId());
        e.setCustomerEmail(o.getCustomerEmail());
        e.setTotalAmount(o.getTotalAmount());
        e.setStatus(OrderEntity.OrderStatus.valueOf(o.getStatus().name()));
        e.setCreatedAt(o.getCreatedAt() != null ? o.getCreatedAt() : java.time.LocalDateTime.now());
        e.setUpdatedAt(o.getUpdatedAt() != null ? o.getUpdatedAt() : java.time.LocalDateTime.now());

        List<OrderItemEntity> itemEntities = new ArrayList<>();
        for (OrderItem item : o.getItems()) {
            OrderItemEntity ie = new OrderItemEntity();
            ie.setId(item.getId());
            ie.setProduct(productMapper.toEntity(item.getProduct()));
            ie.setQuantity(item.getQuantity());
            ie.setUnitPrice(item.getUnitPrice());
            ie.setOrder(e);
            itemEntities.add(ie);
        }
        e.setItems(itemEntities);
        return e;
    }

    public List<Order> toDomainList(List<OrderEntity> entities) {
        return entities.stream().map(this::toDomain).toList();
    }
}


