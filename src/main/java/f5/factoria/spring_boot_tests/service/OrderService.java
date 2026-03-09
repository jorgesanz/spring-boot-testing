package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.dto.CreateOrderRequest;
import f5.factoria.spring_boot_tests.dto.CreateOrderItemRequest;
import f5.factoria.spring_boot_tests.dto.OrderDTO;
import f5.factoria.spring_boot_tests.dto.OrderItemDTO;
import f5.factoria.spring_boot_tests.entity.Order;
import f5.factoria.spring_boot_tests.entity.OrderItem;
import f5.factoria.spring_boot_tests.entity.Product;
import f5.factoria.spring_boot_tests.repository.OrderRepository;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        validateOrderRequest(request);

        Order order = new Order();
        order.setCustomerEmail(request.customerEmail());

        for (CreateOrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado con id: " + itemRequest.productId()));

            if (!product.isAvailable()) {
                throw new IllegalStateException(
                        "El producto " + product.getName() + " no está disponible");
            }

            if (itemRequest.quantity() > product.getStock()) {
                throw new IllegalStateException(
                        "Stock insuficiente para " + product.getName() +
                        ". Disponible: " + product.getStock());
            }

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());

            product.decreaseStock(itemRequest.quantity());
            order.addItem(item);
        }

        Order saved = orderRepository.save(order);
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrder(Long id) {
        return orderRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByCustomer(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del cliente no puede estar vacío");
        }
        return orderRepository.findByCustomerEmail(email)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            return orderRepository.findByStatus(orderStatus)
                    .stream()
                    .map(this::toDTO)
                    .toList();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de pedido inválido: " + status);
        }
    }

    @Transactional
    public OrderDTO confirmOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));

        order.confirm();
        Order updated = orderRepository.save(order);
        return toDTO(updated);
    }

    @Transactional
    public OrderDTO cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con id: " + id));

        // Restaurar el stock de los productos
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
        }

        order.cancel();
        Order updated = orderRepository.save(order);
        return toDTO(updated);
    }

    private void validateOrderRequest(CreateOrderRequest request) {
        if (request.customerEmail() == null || request.customerEmail().isBlank()) {
            throw new IllegalArgumentException("El email del cliente no puede estar vacío");
        }
        if (!request.customerEmail().contains("@")) {
            throw new IllegalArgumentException("El email del cliente no es válido");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un artículo");
        }
    }

    private OrderDTO toDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(item -> new OrderItemDTO(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderDTO(
                order.getId(),
                order.getCustomerEmail(),
                itemDTOs,
                order.getTotalAmount(),
                order.getStatus().toString(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}


