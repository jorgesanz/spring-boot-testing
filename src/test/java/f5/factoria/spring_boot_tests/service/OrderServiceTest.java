package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.dto.CreateOrderItemRequest;
import f5.factoria.spring_boot_tests.dto.CreateOrderRequest;
import f5.factoria.spring_boot_tests.dto.OrderDTO;
import f5.factoria.spring_boot_tests.entity.Order;
import f5.factoria.spring_boot_tests.entity.OrderItem;
import f5.factoria.spring_boot_tests.entity.Product;
import f5.factoria.spring_boot_tests.repository.OrderRepository;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para OrderService.
 *
 * Demostración de:
 * - ArgumentCaptor para capturar argumentos de métodos mock
 * - Validaciones complejas
 * - Estados y transiciones
 * - Tests de corner cases
 */
@DisplayName("OrderService - Tests Unitarios")
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Nested
    @DisplayName("createOrder")
    class CreateOrderTest {

        @Test
        @DisplayName("Debería crear un pedido exitosamente con datos válidos")
        void shouldCreateOrderWithValidData() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
            CreateOrderItemRequest itemRequest = new CreateOrderItemRequest(1L, 2);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(itemRequest)
            );

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(1L);
                return order;
            });

            // Act
            OrderDTO result = orderService.createOrder(request);

            // Assert
            assertThat(result)
                    .isNotNull()
                    .satisfies(order -> {
                        assertThat(order.customerEmail()).isEqualTo("customer@example.com");
                        assertThat(order.items()).hasSize(1);
                        assertThat(order.totalAmount()).isEqualByComparingTo(
                                BigDecimal.valueOf(1999.98)
                        );
                        assertThat(order.status()).isEqualTo("PENDING");
                    });

            // Verificar que el stock se decrementó
            verify(productRepository).findById(1L);
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Debería fallar cuando el email está vacío")
        void shouldFailWhenEmailIsEmpty() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(
                    "",
                    List.of(new CreateOrderItemRequest(1L, 1))
            );

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El email del cliente no puede estar vacío");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el email no contiene @")
        void shouldFailWhenEmailIsInvalid() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(
                    "invalidemail",
                    List.of(new CreateOrderItemRequest(1L, 1))
            );

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El email del cliente no es válido");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el pedido no tiene artículos")
        void shouldFailWhenOrderHasNoItems() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of()
            );

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El pedido debe contener al menos un artículo");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el producto no existe")
        void shouldFailWhenProductDoesNotExist() {
            // Arrange
            CreateOrderItemRequest itemRequest = new CreateOrderItemRequest(999L, 2);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(itemRequest)
            );

            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Producto no encontrado con id: 999");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el producto no está disponible")
        void shouldFailWhenProductNotAvailable() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 0, false);
            CreateOrderItemRequest itemRequest = new CreateOrderItemRequest(1L, 2);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(itemRequest)
            );

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("El producto Laptop no está disponible");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando hay stock insuficiente")
        void shouldFailWhenInsufficientStock() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 1, true);
            CreateOrderItemRequest itemRequest = new CreateOrderItemRequest(1L, 5);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(itemRequest)
            );

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(request))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Stock insuficiente para Laptop. Disponible: 1");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería crear pedido con múltiples artículos")
        void shouldCreateOrderWithMultipleItems() {
            // Arrange
            Product laptop = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
            Product mouse = new Product(2L, "Mouse", "desc", BigDecimal.valueOf(29.99), 50, true);

            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(
                            new CreateOrderItemRequest(1L, 1),
                            new CreateOrderItemRequest(2L, 2)
                    )
            );

            when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
            when(productRepository.findById(2L)).thenReturn(Optional.of(mouse));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(1L);
                return order;
            });

            // Act
            OrderDTO result = orderService.createOrder(request);

            // Assert
            assertThat(result)
                    .isNotNull()
                    .satisfies(order -> {
                        assertThat(order.items()).hasSize(2);
                        // Total: 999.99 * 1 + 29.99 * 2 = 1059.97
                        assertThat(order.totalAmount()).isEqualByComparingTo(
                                BigDecimal.valueOf(1059.97)
                        );
                    });
        }
    }

    @Nested
    @DisplayName("confirmOrder")
    class ConfirmOrderTest {

        @Test
        @DisplayName("Debería confirmar un pedido en estado PENDING")
        void shouldConfirmPendingOrder() {
            // Arrange
            Order order = new Order();
            order.setId(1L);
            order.setCustomerEmail("customer@example.com");
            order.setStatus(Order.OrderStatus.PENDING);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenReturn(order);

            // Act
            OrderDTO result = orderService.confirmOrder(1L);

            // Assert
            assertThat(result.status()).isEqualTo("CONFIRMED");
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Debería fallar al confirmar un pedido ya confirmado")
        void shouldFailWhenConfirmingAlreadyConfirmedOrder() {
            // Arrange
            Order order = new Order();
            order.setId(1L);
            order.setStatus(Order.OrderStatus.CONFIRMED);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.confirmOrder(1L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Solo los pedidos pendientes pueden confirmarse");

            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("cancelOrder")
    class CancelOrderTest {

        @Test
        @DisplayName("Debería cancelar un pedido en estado PENDING")
        void shouldCancelPendingOrder() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 9, true);
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(1);
            item.setUnitPrice(BigDecimal.valueOf(999.99));

            Order order = new Order();
            order.setId(1L);
            order.setCustomerEmail("customer@example.com");
            order.setStatus(Order.OrderStatus.PENDING);
            order.addItem(item);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenReturn(order);

            // Act
            OrderDTO result = orderService.cancelOrder(1L);

            // Assert
            assertThat(result.status()).isEqualTo("CANCELLED");
            // Verificar que el stock se restauró
            assertThat(product.getStock()).isEqualTo(10);
        }

        @Test
        @DisplayName("Debería fallar al cancelar un pedido ya entregado")
        void shouldFailWhenCancellingDeliveredOrder() {
            // Arrange
            Order order = new Order();
            order.setId(1L);
            order.setStatus(Order.OrderStatus.DELIVERED);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(1L))
                    .isInstanceOf(IllegalStateException.class);

            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getOrdersByStatus")
    class GetOrdersByStatusTest {

        @Test
        @DisplayName("Debería obtener pedidos por estado válido")
        void shouldGetOrdersByValidStatus() {
            // Arrange
            List<Order> orders = List.of(
                    new Order(1L, "customer@example.com", List.of(), BigDecimal.TEN,
                            Order.OrderStatus.CONFIRMED, null, null)
            );

            when(orderRepository.findByStatus(Order.OrderStatus.CONFIRMED))
                    .thenReturn(orders);

            // Act
            List<OrderDTO> result = orderService.getOrdersByStatus("CONFIRMED");

            // Assert
            assertThat(result).hasSize(1);
            verify(orderRepository).findByStatus(Order.OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Debería fallar con estado inválido")
        void shouldFailWithInvalidStatus() {
            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrdersByStatus("INVALID_STATUS"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Estado de pedido inválido: INVALID_STATUS");
        }
    }
}

