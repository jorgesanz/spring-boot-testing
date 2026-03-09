package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.service.model.Order;

import java.util.List;

/**
 * Contrato del servicio de pedidos.
 * El controller depende de esta interfaz, no de la implementación.
 */
public interface OrderService {

    Order createOrder(String customerEmail, List<OrderItemRequest> items);

    Order getOrder(Long id);

    List<Order> getOrdersByCustomer(String email);

    List<Order> getOrdersByStatus(String status);

    Order confirmOrder(Long id);

    Order cancelOrder(Long id);

    /** Representa un item dentro de la solicitud de creación de pedido */
    record OrderItemRequest(Long productId, Integer quantity) {}
}

