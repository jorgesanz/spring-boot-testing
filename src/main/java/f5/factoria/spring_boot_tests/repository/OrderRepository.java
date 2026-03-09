package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.service.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de pedidos que usa el servicio.
 * La implementación vive en esta misma capa (repository).
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findByCustomerEmail(String email);

    List<Order> findByStatus(Order.OrderStatus status);
}

