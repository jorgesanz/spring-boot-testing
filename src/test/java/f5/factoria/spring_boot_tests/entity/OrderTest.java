package f5.factoria.spring_boot_tests.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para la entidad Order.
 *
 * Demostración de:
 * - Tests de agregados y relaciones
 * - Tests de máquinas de estado (Order Status)
 * - Tests de cálculos
 */
@DisplayName("Order Entity - Tests Unitarios")
class OrderTest {

    @Nested
    @DisplayName("addItem")
    class AddItemTest {

        @Test
        @DisplayName("Debería agregar un artículo al pedido")
        void shouldAddItem() {
            // Arrange
            Order order = new Order();
            order.setId(1L);

            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(2);
            item.setUnitPrice(BigDecimal.valueOf(999.99));

            // Act
            order.addItem(item);

            // Assert
            assertThat(order.getItems())
                    .hasSize(1)
                    .contains(item);
            assertThat(item.getOrder()).isEqualTo(order);
        }

        @Test
        @DisplayName("Debería recalcular el total al agregar un artículo")
        void shouldRecalculateTotalWhenAddingItem() {
            // Arrange
            Order order = new Order();

            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(2);
            item.setUnitPrice(BigDecimal.valueOf(999.99));

            // Act
            order.addItem(item);

            // Assert - Total: 999.99 * 2 = 1999.98
            assertThat(order.getTotalAmount())
                    .isEqualByComparingTo(BigDecimal.valueOf(1999.98));
        }

        @Test
        @DisplayName("Debería agregar múltiples artículos correctamente")
        void shouldAddMultipleItems() {
            // Arrange
            Order order = new Order();

            Product laptop = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);
            OrderItem item1 = new OrderItem();
            item1.setProduct(laptop);
            item1.setQuantity(1);
            item1.setUnitPrice(BigDecimal.valueOf(999.99));

            Product mouse = new Product(2L, "Mouse", "desc", BigDecimal.valueOf(29.99), 50, true);
            OrderItem item2 = new OrderItem();
            item2.setProduct(mouse);
            item2.setQuantity(2);
            item2.setUnitPrice(BigDecimal.valueOf(29.99));

            // Act
            order.addItem(item1);
            order.addItem(item2);

            // Assert
            assertThat(order.getItems()).hasSize(2);
            // Total: 999.99 + (29.99 * 2) = 1059.97
            assertThat(order.getTotalAmount())
                    .isEqualByComparingTo(BigDecimal.valueOf(1059.97));
        }
    }

    @Nested
    @DisplayName("removeItem")
    class RemoveItemTest {

        @Test
        @DisplayName("Debería eliminar un artículo del pedido")
        void shouldRemoveItem() {
            // Arrange
            Order order = new Order();
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.valueOf(999.99), 10, true);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(1);
            item.setUnitPrice(BigDecimal.valueOf(999.99));

            order.addItem(item);

            // Act
            order.removeItem(item);

            // Assert
            assertThat(order.getItems()).isEmpty();
            assertThat(item.getOrder()).isNull();
            assertThat(order.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("canBeCancelled")
    class CanBeCancelledTest {

        @Test
        @DisplayName("Debería poder cancelar un pedido PENDING")
        void shouldBeCancelableWhenPending() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.PENDING);

            // Act & Assert
            assertThat(order.canBeCancelled()).isTrue();
        }

        @Test
        @DisplayName("Debería poder cancelar un pedido CONFIRMED")
        void shouldBeCancelableWhenConfirmed() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.CONFIRMED);

            // Act & Assert
            assertThat(order.canBeCancelled()).isTrue();
        }

        @Test
        @DisplayName("No debería poder cancelar un pedido SHIPPED")
        void shouldNotBeCancelableWhenShipped() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.SHIPPED);

            // Act & Assert
            assertThat(order.canBeCancelled()).isFalse();
        }

        @Test
        @DisplayName("No debería poder cancelar un pedido DELIVERED")
        void shouldNotBeCancelableWhenDelivered() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.DELIVERED);

            // Act & Assert
            assertThat(order.canBeCancelled()).isFalse();
        }
    }

    @Nested
    @DisplayName("confirm")
    class ConfirmTest {

        @Test
        @DisplayName("Debería confirmar un pedido PENDING")
        void shouldConfirmPendingOrder() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.PENDING);

            // Act
            order.confirm();

            // Assert
            assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.CONFIRMED);
            assertThat(order.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Debería fallar al confirmar un pedido CONFIRMED")
        void shouldFailConfirmingConfirmedOrder() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.CONFIRMED);

            // Act & Assert
            assertThatThrownBy(order::confirm)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Solo los pedidos pendientes pueden confirmarse");
        }
    }

    @Nested
    @DisplayName("cancel")
    class CancelTest {

        @Test
        @DisplayName("Debería cancelar un pedido PENDING")
        void shouldCancelPendingOrder() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.PENDING);

            // Act
            order.cancel();

            // Assert
            assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);
            assertThat(order.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Debería cancelar un pedido CONFIRMED")
        void shouldCancelConfirmedOrder() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.CONFIRMED);

            // Act
            order.cancel();

            // Assert
            assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);
        }

        @Test
        @DisplayName("Debería fallar al cancelar un pedido DELIVERED")
        void shouldFailCancellingDeliveredOrder() {
            // Arrange
            Order order = new Order();
            order.setStatus(Order.OrderStatus.DELIVERED);

            // Act & Assert
            assertThatThrownBy(order::cancel)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Este pedido no puede ser cancelado");
        }
    }
}

