package f5.factoria.spring_boot_tests.controller.mapper;

import f5.factoria.spring_boot_tests.controller.dto.OrderResponse;
import f5.factoria.spring_boot_tests.controller.dto.OrderItemResponse;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de la capa controller: convierte entre DTOs HTTP y objetos de dominio Order.
 */
@Component
public class OrderMapper {

    public OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerEmail(),
                order.getItems().stream().map(this::toItemResponse).toList(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    public List<OrderResponse> toResponseList(List<Order> orders) {
        return orders.stream().map(this::toResponse).toList();
    }
}

