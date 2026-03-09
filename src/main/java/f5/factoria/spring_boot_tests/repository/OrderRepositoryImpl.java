package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.mapper.OrderEntityMapper;
import f5.factoria.spring_boot_tests.service.model.Order;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private final JpaOrderRepository jpa;
    private final OrderEntityMapper mapper;

    public OrderRepositoryImpl(JpaOrderRepository jpa, OrderEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = mapper.toEntity(order);
        entity.getItems().forEach(item -> item.setOrder(entity));
        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Order> findByCustomerEmail(String email) {
        return mapper.toDomainList(jpa.findByCustomerEmail(email));
    }

    @Override
    public List<Order> findByStatus(Order.OrderStatus status) {
        return mapper.toDomainList(jpa.findByStatus(OrderEntity.OrderStatus.valueOf(status.name())));
    }
}

