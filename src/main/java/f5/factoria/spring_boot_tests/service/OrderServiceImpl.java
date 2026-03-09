package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.repository.OrderRepository;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public Order createOrder(String customerEmail, List<OrderItemRequest> items) {
        validateEmail(customerEmail);
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un artículo");
        }

        Order order = new Order();
        order.setCustomerEmail(customerEmail);

        for (OrderItemRequest itemReq : items) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado con id: " + itemReq.productId()));

            if (!product.isAvailable()) {
                throw new IllegalStateException("El producto " + product.getName() + " no está disponible");
            }
            if (itemReq.quantity() > product.getStock()) {
                throw new IllegalStateException(
                        "Stock insuficiente para " + product.getName() + ". Disponible: " + product.getStock());
            }

            product.decreaseStock(itemReq.quantity());
            productRepository.save(product);

            order.addItem(new OrderItem(null, product, itemReq.quantity(), product.getPrice()));
        }

        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del cliente no puede estar vacío");
        }
        return orderRepository.findByCustomerEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            return orderRepository.findByStatus(orderStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de pedido inválido: " + status);
        }
    }

    @Override
    @Transactional
    public Order confirmOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));
        order.confirm();
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));

        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
            productRepository.save(item.getProduct());
        }

        order.cancel();
        return orderRepository.save(order);
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del cliente no puede estar vacío");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("El email del cliente no es válido");
        }
    }
}



