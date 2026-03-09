package f5.factoria.spring_boot_tests.repository.mapper;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.entity.OrderItemEntity;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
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
 * Tests unitarios para OrderEntityMapper.
 *
 * Tests puros sin Spring: instanciamos los mappers directamente con new.
 *
 * Verificamos:
 * - OrderEntity → Order de dominio (toDomain), incluyendo items y relaciones
 * - Order de dominio → OrderEntity (toEntity), incluyendo FK de items
 * - Lista de entidades → lista de dominio (toDomainList)
 * - Conversión de estados (enum OrderStatus)
 */
@DisplayName("OrderEntityMapper - Tests Unitarios")
class OrderEntityMapperTest {

    private OrderEntityMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OrderEntityMapper(new ProductEntityMapper());
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------
    private ProductEntity productoEntidad(Long id, String nombre, BigDecimal precio) {
        ProductEntity p = new ProductEntity();
        p.setId(id);
        p.setName(nombre);
        p.setDescription("desc");
        p.setPrice(precio);
        p.setStock(5);
        p.setActive(true);
        return p;
    }

    private OrderEntity pedidoEntidad(String email, OrderEntity.OrderStatus status) {
        OrderEntity e = new OrderEntity();
        e.setId(1L);
        e.setCustomerEmail(email);
        e.setTotalAmount(BigDecimal.valueOf(500));
        e.setStatus(status);
        e.setCreatedAt(LocalDateTime.of(2025, 3, 1, 9, 0));
        e.setUpdatedAt(LocalDateTime.of(2025, 3, 1, 9, 0));
        return e;
    }

    private OrderItemEntity itemEntidad(OrderEntity pedido, ProductEntity producto, int cantidad, BigDecimal precio) {
        OrderItemEntity ie = new OrderItemEntity();
        ie.setId(10L);
        ie.setOrder(pedido);
        ie.setProduct(producto);
        ie.setQuantity(cantidad);
        ie.setUnitPrice(precio);
        return ie;
    }

    private Product productoDominio() {
        return new Product(2L, "Mouse", "desc", BigDecimal.valueOf(25), 10, true);
    }

    private Order pedidoDominio(Order.OrderStatus status) {
        OrderItem item = new OrderItem(10L, productoDominio(), 3, productoDominio().getPrice());
        Order o = new Order();
        o.setId(1L);
        o.setCustomerEmail("cliente@test.com");
        o.setStatus(status);
        o.setCreatedAt(LocalDateTime.of(2025, 3, 1, 9, 0));
        o.setUpdatedAt(LocalDateTime.of(2025, 3, 1, 9, 0));
        o.addItem(item);
        return o;
    }

    // -------------------------------------------------------
    // toDomain — OrderEntity → Order
    // -------------------------------------------------------
    @Nested
    @DisplayName("toDomain(OrderEntity)")
    class ToDomainTest {

        @Test
        @DisplayName("Debería mapear los campos principales del pedido")
        void shouldMapMainOrderFields() {
            // Arrange
            OrderEntity entidad = pedidoEntidad("cliente@test.com", OrderEntity.OrderStatus.PENDING);

            // Act
            Order resultado = mapper.toDomain(entidad);

            // Assert
            assertThat(resultado.getId()).isEqualTo(1L);
            assertThat(resultado.getCustomerEmail()).isEqualTo("cliente@test.com");
            assertThat(resultado.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
            assertThat(resultado.getCreatedAt()).isEqualTo(LocalDateTime.of(2025, 3, 1, 9, 0));
        }

        @Test
        @DisplayName("Debería convertir el enum OrderStatus de entidad a dominio")
        void shouldConvertStatusEnum() {
            assertThat(mapper.toDomain(pedidoEntidad("a@b.com", OrderEntity.OrderStatus.CONFIRMED)).getStatus())
                    .isEqualTo(Order.OrderStatus.CONFIRMED);
            assertThat(mapper.toDomain(pedidoEntidad("a@b.com", OrderEntity.OrderStatus.CANCELLED)).getStatus())
                    .isEqualTo(Order.OrderStatus.CANCELLED);
        }

        @Test
        @DisplayName("Debería mapear los items del pedido incluyendo el producto")
        void shouldMapItemsWithProduct() {
            // Arrange
            OrderEntity entidad = pedidoEntidad("cli@test.com", OrderEntity.OrderStatus.PENDING);
            ProductEntity producto = productoEntidad(5L, "Auriculares", BigDecimal.valueOf(80));
            OrderItemEntity item = itemEntidad(entidad, producto, 2, BigDecimal.valueOf(80));
            entidad.setItems(List.of(item));

            // Act
            Order resultado = mapper.toDomain(entidad);

            // Assert
            assertThat(resultado.getItems()).hasSize(1);
            assertThat(resultado.getItems().get(0).getId()).isEqualTo(10L);
            assertThat(resultado.getItems().get(0).getQuantity()).isEqualTo(2);
            assertThat(resultado.getItems().get(0).getUnitPrice()).isEqualByComparingTo(BigDecimal.valueOf(80));
            assertThat(resultado.getItems().get(0).getProduct().getName()).isEqualTo("Auriculares");
        }

        @Test
        @DisplayName("Debería mapear pedido sin items con lista vacía")
        void shouldMapOrderWithNoItems() {
            // Arrange
            OrderEntity entidad = pedidoEntidad("cli@test.com", OrderEntity.OrderStatus.PENDING);

            // Act
            Order resultado = mapper.toDomain(entidad);

            // Assert
            assertThat(resultado.getItems()).isEmpty();
        }
    }

    // -------------------------------------------------------
    // toEntity — Order → OrderEntity
    // -------------------------------------------------------
    @Nested
    @DisplayName("toEntity(Order)")
    class ToEntityTest {

        @Test
        @DisplayName("Debería mapear los campos principales del pedido a la entidad")
        void shouldMapMainOrderFieldsToEntity() {
            // Arrange
            Order pedido = pedidoDominio(Order.OrderStatus.PENDING);

            // Act
            OrderEntity resultado = mapper.toEntity(pedido);

            // Assert
            assertThat(resultado.getId()).isEqualTo(1L);
            assertThat(resultado.getCustomerEmail()).isEqualTo("cliente@test.com");
            assertThat(resultado.getStatus()).isEqualTo(OrderEntity.OrderStatus.PENDING);
        }

        @Test
        @DisplayName("Debería convertir el enum OrderStatus de dominio a entidad")
        void shouldConvertStatusFromDomainToEntity() {
            Order confirmado = pedidoDominio(Order.OrderStatus.CONFIRMED);

            assertThat(mapper.toEntity(confirmado).getStatus())
                    .isEqualTo(OrderEntity.OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Debería mapear los items a entidades con el producto")
        void shouldMapItemsToEntities() {
            // Arrange
            Order pedido = pedidoDominio(Order.OrderStatus.PENDING);

            // Act
            OrderEntity resultado = mapper.toEntity(pedido);

            // Assert
            assertThat(resultado.getItems()).hasSize(1);
            assertThat(resultado.getItems().get(0).getId()).isEqualTo(10L);
            assertThat(resultado.getItems().get(0).getQuantity()).isEqualTo(3);
            assertThat(resultado.getItems().get(0).getProduct().getName()).isEqualTo("Mouse");
        }

        @Test
        @DisplayName("Debería usar LocalDateTime.now() si createdAt es null")
        void shouldUseFallbackDateWhenCreatedAtIsNull() {
            // Arrange
            Order pedido = new Order();
            pedido.setCustomerEmail("sin@fecha.com");
            // createdAt y updatedAt son null

            // Act
            OrderEntity resultado = mapper.toEntity(pedido);

            // Assert — el mapper asigna now() si son null, no deben ser null en la entidad
            assertThat(resultado.getCreatedAt()).isNotNull();
            assertThat(resultado.getUpdatedAt()).isNotNull();
        }
    }

    // -------------------------------------------------------
    // toDomainList — List<OrderEntity> → List<Order>
    // -------------------------------------------------------
    @Nested
    @DisplayName("toDomainList(List<OrderEntity>)")
    class ToDomainListTest {

        @Test
        @DisplayName("Debería convertir una lista de entidades a objetos de dominio")
        void shouldMapListOfEntities() {
            // Arrange
            OrderEntity e1 = pedidoEntidad("a@test.com", OrderEntity.OrderStatus.PENDING);
            OrderEntity e2 = pedidoEntidad("b@test.com", OrderEntity.OrderStatus.CONFIRMED);
            e2.setId(2L);

            // Act
            List<Order> resultado = mapper.toDomainList(List.of(e1, e2));

            // Assert
            assertThat(resultado).hasSize(2);
            assertThat(resultado.get(0).getCustomerEmail()).isEqualTo("a@test.com");
            assertThat(resultado.get(1).getStatus()).isEqualTo(Order.OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Debería devolver lista vacía si la entrada está vacía")
        void shouldReturnEmptyListForEmptyInput() {
            assertThat(mapper.toDomainList(List.of())).isEmpty();
        }
    }
}

