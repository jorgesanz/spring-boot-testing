package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.repository.OrderRepository;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import f5.factoria.spring_boot_tests.service.OrderService.OrderItemRequest;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
 * Tests unitarios para OrderServiceImpl.
 *
 * Demostración de:
 * - ArgumentCaptor para capturar argumentos de métodos mock
 * - Validaciones complejas
 * - Estados y transiciones
 * - Tests de corner cases
 */
@DisplayName("OrderServiceImpl - Tests Unitarios")
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Product laptop() {
        return new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
    }

    private Product mouse() {
        return new Product(2L, "Mouse", "desc", BigDecimal.valueOf(29.99), 50, true);
    }

    @Nested
    @DisplayName("createOrder")
    class CreateOrderTest {

        @Test
        @DisplayName("Debería crear un pedido exitosamente con datos válidos")
        void shouldCreateOrderWithValidData() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(laptop()));
            when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // Act
            Order result = orderService.createOrder("customer@example.com",
                    List.of(new OrderItemRequest(1L, 2)));

            // Assert
            assertThat(result.getCustomerEmail()).isEqualTo("customer@example.com");
            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(1999.98));
            assertThat(result.getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        }

        @Test
        @DisplayName("Debería fallar cuando el email está vacío")
        void shouldFailWhenEmailIsEmpty() {
            assertThatThrownBy(() -> orderService.createOrder("", List.of(new OrderItemRequest(1L, 1))))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El email del cliente no puede estar vacío");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el email no contiene @")
        void shouldFailWhenEmailIsInvalid() {
            assertThatThrownBy(() -> orderService.createOrder("invalidemail", List.of(new OrderItemRequest(1L, 1))))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El email del cliente no es válido");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el pedido no tiene artículos")
        void shouldFailWhenOrderHasNoItems() {
            assertThatThrownBy(() -> orderService.createOrder("c@e.com", List.of()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El pedido debe contener al menos un artículo");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el producto no existe")
        void shouldFailWhenProductDoesNotExist() {
            when(productRepository.findById(999L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> orderService.createOrder("c@e.com", List.of(new OrderItemRequest(999L, 2))))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Producto no encontrado con id: 999");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el producto no está disponible")
        void shouldFailWhenProductNotAvailable() {
            Product unavailable = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 0, false);
            when(productRepository.findById(1L)).thenReturn(Optional.of(unavailable));
            assertThatThrownBy(() -> orderService.createOrder("c@e.com", List.of(new OrderItemRequest(1L, 1))))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("El producto Laptop no está disponible");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando hay stock insuficiente")
        void shouldFailWhenInsufficientStock() {
            Product lowStock = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 1, true);
            when(productRepository.findById(1L)).thenReturn(Optional.of(lowStock));
            assertThatThrownBy(() -> orderService.createOrder("c@e.com", List.of(new OrderItemRequest(1L, 5))))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Stock insuficiente para Laptop. Disponible: 1");
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería crear pedido con múltiples artículos")
        void shouldCreateOrderWithMultipleItems() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(laptop()));
            when(productRepository.findById(2L)).thenReturn(Optional.of(mouse()));
            when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // Act
            Order result = orderService.createOrder("c@e.com", List.of(
                    new OrderItemRequest(1L, 1),
                    new OrderItemRequest(2L, 2)
            ));

            // Assert
            assertThat(result.getItems()).hasSize(2);
            // 999.99 + (29.99 * 2) = 1059.97
            assertThat(result.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(1059.97));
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
            order.setCustomerEmail("customer@example.com");
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // Act
            Order result = orderService.confirmOrder(1L);

            // Assert
            assertThat(result.getStatus()).isEqualTo(Order.OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Debería fallar al confirmar un pedido ya confirmado")
        void shouldFailWhenConfirmingAlreadyConfirmedOrder() {
            Order order = new Order();
            order.confirm();
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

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
        @DisplayName("Debería cancelar un pedido en estado PENDING y restaurar stock")
        void shouldCancelPendingOrderAndRestoreStock() {
            // Arrange
            Product p = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 9, true);
            Order order = new Order();
            order.addItem(new OrderItem(1L, p, 1, p.getPrice()));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // Act
            Order result = orderService.cancelOrder(1L);

            // Assert
            assertThat(result.getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);
            assertThat(p.getStock()).isEqualTo(10); // stock restaurado
        }

        @Test
        @DisplayName("Debería fallar al cancelar un pedido ya entregado")
        void shouldFailWhenCancellingDeliveredOrder() {
            Order order = new Order();
            order.setStatus(Order.OrderStatus.DELIVERED);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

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
            Order order = new Order();
            order.setStatus(Order.OrderStatus.CONFIRMED);
            when(orderRepository.findByStatus(Order.OrderStatus.CONFIRMED)).thenReturn(List.of(order));

            List<Order> result = orderService.getOrdersByStatus("CONFIRMED");

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Debería fallar con estado inválido")
        void shouldFailWithInvalidStatus() {
            assertThatThrownBy(() -> orderService.getOrdersByStatus("INVALID_STATUS"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Estado de pedido inválido: INVALID_STATUS");
        }
    }
}

