package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaOrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByCustomerEmail(String email);
    List<OrderEntity> findByStatus(OrderEntity.OrderStatus status);
}


