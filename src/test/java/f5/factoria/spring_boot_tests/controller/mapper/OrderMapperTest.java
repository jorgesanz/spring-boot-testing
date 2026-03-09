package f5.factoria.spring_boot_tests.controller.mapper;

import f5.factoria.spring_boot_tests.controller.dto.OrderItemResponse;
import f5.factoria.spring_boot_tests.controller.dto.OrderResponse;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para OrderMapper (implementación manual con @Component).
 *
 * Son tests puros sin Spring: instanciamos el mapper directamente con new.
 *
 * Verificamos:
 * - OrderItem → OrderItemResponse (id, producto, cantidad, precio, subtotal)
 * - Order → OrderResponse (todos los campos, items incluidos)
 * - Lista de pedidos → lista de respuestas
 */
@DisplayName("OrderMapper - Tests Unitarios")
class OrderMapperTest {

    private OrderMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OrderMapper();
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------
    private Product laptop() {
        return new Product(10L, "Laptop Dell", "desc", BigDecimal.valueOf(999), 5, true);
    }

    private OrderItem itemLaptop(int cantidad) {
        return new OrderItem(1L, laptop(), cantidad, laptop().getPrice());
    }

    private Order pedidoConItem() {
        Order order = new Order();
        order.setId(100L);
        order.setCustomerEmail("cliente@test.com");
        order.setStatus(Order.OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.of(2025, 1, 15, 10, 0));
        order.setUpdatedAt(LocalDateTime.of(2025, 1, 15, 10, 0));
        order.addItem(itemLaptop(2));
        return order;
    }

    // -------------------------------------------------------
    // toItemResponse — OrderItem → OrderItemResponse
    // -------------------------------------------------------
    @Nested
    @DisplayName("toItemResponse(OrderItem)")
    class ToItemResponseTest {

        @Test
        @DisplayName("Debería mapear todos los campos del item a la respuesta")
        void shouldMapAllItemFields() {
            // Arrange
            OrderItem item = itemLaptop(3);

            // Act
            OrderItemResponse resultado = mapper.toItemResponse(item);

            // Assert
            assertThat(resultado.id()).isEqualTo(1L);
            assertThat(resultado.productId()).isEqualTo(10L);
            assertThat(resultado.productName()).isEqualTo("Laptop Dell");
            assertThat(resultado.quantity()).isEqualTo(3);
            assertThat(resultado.unitPrice()).isEqualByComparingTo(BigDecimal.valueOf(999));
        }

        @Test
        @DisplayName("Debería calcular el subtotal correctamente (unitPrice × cantidad)")
        void shouldCalculateSubtotalCorrectly() {
            // Arrange
            OrderItem item = itemLaptop(2); // 999 × 2 = 1998

            // Act
            OrderItemResponse resultado = mapper.toItemResponse(item);

            // Assert
            assertThat(resultado.subtotal()).isEqualByComparingTo(BigDecimal.valueOf(1998));
        }
    }

    // -------------------------------------------------------
    // toResponse — Order → OrderResponse
    // -------------------------------------------------------
    @Nested
    @DisplayName("toResponse(Order)")
    class ToResponseTest {

        @Test
        @DisplayName("Debería mapear todos los campos del pedido a la respuesta")
        void shouldMapAllOrderFields() {
            // Arrange
            Order pedido = pedidoConItem();

            // Act
            OrderResponse resultado = mapper.toResponse(pedido);

            // Assert
            assertThat(resultado.id()).isEqualTo(100L);
            assertThat(resultado.customerEmail()).isEqualTo("cliente@test.com");
            assertThat(resultado.status()).isEqualTo("PENDING");
            assertThat(resultado.createdAt()).isEqualTo(LocalDateTime.of(2025, 1, 15, 10, 0));
            assertThat(resultado.updatedAt()).isEqualTo(LocalDateTime.of(2025, 1, 15, 10, 0));
        }

        @Test
        @DisplayName("Debería incluir los items mapeados en la respuesta")
        void shouldIncludeMappedItems() {
            // Arrange
            Order pedido = pedidoConItem();

            // Act
            OrderResponse resultado = mapper.toResponse(pedido);

            // Assert
            assertThat(resultado.items()).hasSize(1);
            assertThat(resultado.items().get(0).productName()).isEqualTo("Laptop Dell");
            assertThat(resultado.items().get(0).quantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("Debería reflejar el totalAmount del pedido")
        void shouldReflectTotalAmount() {
            // Arrange
            Order pedido = pedidoConItem(); // 999 × 2 = 1998

            // Act
            OrderResponse resultado = mapper.toResponse(pedido);

            // Assert
            assertThat(resultado.totalAmount()).isEqualByComparingTo(BigDecimal.valueOf(1998));
        }

        @Test
        @DisplayName("Debería mapear el estado como String")
        void shouldMapStatusAsString() {
            // Arrange
            Order pedido = pedidoConItem();
            pedido.confirm();

            // Act
            OrderResponse resultado = mapper.toResponse(pedido);

            // Assert
            assertThat(resultado.status()).isEqualTo("CONFIRMED");
        }

        @Test
        @DisplayName("Debería mapear pedido sin items con lista vacía")
        void shouldMapOrderWithoutItems() {
            // Arrange
            Order pedido = new Order();
            pedido.setId(200L);
            pedido.setCustomerEmail("vacio@test.com");
            pedido.setCreatedAt(LocalDateTime.now());
            pedido.setUpdatedAt(LocalDateTime.now());

            // Act
            OrderResponse resultado = mapper.toResponse(pedido);

            // Assert
            assertThat(resultado.items()).isEmpty();
            assertThat(resultado.totalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    // -------------------------------------------------------
    // toResponseList — List<Order> → List<OrderResponse>
    // -------------------------------------------------------
    @Nested
    @DisplayName("toResponseList(List<Order>)")
    class ToResponseListTest {

        @Test
        @DisplayName("Debería convertir una lista de pedidos correctamente")
        void shouldMapListOfOrders() {
            // Arrange
            Order p1 = pedidoConItem();
            Order p2 = new Order();
            p2.setId(200L);
            p2.setCustomerEmail("otro@test.com");
            p2.setCreatedAt(LocalDateTime.now());
            p2.setUpdatedAt(LocalDateTime.now());

            // Act
            List<OrderResponse> resultado = mapper.toResponseList(List.of(p1, p2));

            // Assert
            assertThat(resultado).hasSize(2);
            assertThat(resultado.get(0).id()).isEqualTo(100L);
            assertThat(resultado.get(1).id()).isEqualTo(200L);
        }

        @Test
        @DisplayName("Debería devolver lista vacía si la entrada está vacía")
        void shouldReturnEmptyListForEmptyInput() {
            // Act
            List<OrderResponse> resultado = mapper.toResponseList(List.of());

            // Assert
            assertThat(resultado).isEmpty();
        }
    }
}

