package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
import f5.factoria.spring_boot_tests.service.model.Order;
import f5.factoria.spring_boot_tests.service.model.OrderItem;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para OrderRepositoryImpl.
 *
 * Demostración de:
 * - Tests de repositorio con relaciones One-to-Many (Order → OrderItem)
 * - Verificación del mapeo bidireccional entidad ↔ dominio
 * - Consultas derivadas de Spring Data JPA (findByCustomerEmail, findByStatus)
 * - Persistencia en cascada de entidades relacionadas
 */
@DisplayName("OrderRepositoryImpl - Tests de Integración")
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:orderrepotest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OrderRepositoryIntegrationTest {

    @Autowired
    private OrderRepositoryImpl orderRepository;

    @Autowired
    private JpaOrderRepository jpaOrderRepository;

    @Autowired
    private JpaProductRepository jpaProductRepository;

    @BeforeEach
    void limpiarBaseDeDatos() {
        jpaOrderRepository.deleteAll();
        jpaProductRepository.deleteAll();
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------
    private ProductEntity guardarProducto(String nombre, BigDecimal precio) {
        ProductEntity p = new ProductEntity();
        p.setName(nombre);
        p.setDescription("desc");
        p.setPrice(precio);
        p.setStock(10);
        p.setActive(true);
        return jpaProductRepository.save(p);
    }

    private Order crearPedidoDominio(String email, ProductEntity producto, int cantidad) {
        Product productoDominio = new Product(
                producto.getId(), producto.getName(), producto.getDescription(),
                producto.getPrice(), producto.getStock(), producto.getActive()
        );
        OrderItem item = new OrderItem(null, productoDominio, cantidad, productoDominio.getPrice());

        Order pedido = new Order();
        pedido.setCustomerEmail(email);
        pedido.addItem(item);
        return pedido;
    }

    // -------------------------------------------------------
    // save
    // -------------------------------------------------------
    @Nested
    @DisplayName("save - guardar pedido")
    class SaveTest {

        @Test
        @DisplayName("Debería persistir un pedido con sus items y devolver el dominio con id")
        void shouldPersistOrderWithItemsAndReturnDomainWithId() {
            // Arrange
            ProductEntity producto = guardarProducto("Laptop", BigDecimal.valueOf(999));
            Order pedido = crearPedidoDominio("cliente@test.com", producto, 2);

            // Act
            Order resultado = orderRepository.save(pedido);

            // Assert
            assertThat(resultado.getId()).isNotNull();
            assertThat(resultado.getCustomerEmail()).isEqualTo("cliente@test.com");
            assertThat(resultado.getItems()).hasSize(1);
            assertThat(resultado.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(1998));
            assertThat(resultado.getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        }

        @Test
        @DisplayName("Debería persistir los items con la referencia al pedido (FK)")
        void shouldPersistItemsWithOrderForeignKey() {
            // Arrange
            ProductEntity producto = guardarProducto("Monitor", BigDecimal.valueOf(300));
            Order pedido = crearPedidoDominio("user@test.com", producto, 1);

            // Act
            Order resultado = orderRepository.save(pedido);

            // Assert — comprobamos directamente en la BD que el item tiene FK al pedido
            OrderEntity entidadGuardada = jpaOrderRepository.findById(resultado.getId()).orElseThrow();
            assertThat(entidadGuardada.getItems()).hasSize(1);
            assertThat(entidadGuardada.getItems().get(0).getOrder().getId())
                    .isEqualTo(resultado.getId());
        }

        @Test
        @DisplayName("Debería actualizar el estado de un pedido existente")
        void shouldUpdateOrderStatus() {
            // Arrange
            ProductEntity producto = guardarProducto("Tablet", BigDecimal.valueOf(400));
            Order pedido = crearPedidoDominio("user@test.com", producto, 1);
            Order guardado = orderRepository.save(pedido);

            // Act — confirmar el pedido y guardar
            guardado.confirm();
            Order actualizado = orderRepository.save(guardado);

            // Assert
            assertThat(actualizado.getStatus()).isEqualTo(Order.OrderStatus.CONFIRMED);
            OrderEntity entidad = jpaOrderRepository.findById(actualizado.getId()).orElseThrow();
            assertThat(entidad.getStatus()).isEqualTo(OrderEntity.OrderStatus.CONFIRMED);
        }
    }

    // -------------------------------------------------------
    // findById
    // -------------------------------------------------------
    @Nested
    @DisplayName("findById - buscar pedido por id")
    class FindByIdTest {

        @Test
        @DisplayName("Debería devolver el pedido con sus items cuando existe")
        void shouldReturnOrderWithItemsWhenFound() {
            // Arrange
            ProductEntity producto = guardarProducto("Auriculares", BigDecimal.valueOf(80));
            Order guardado = orderRepository.save(crearPedidoDominio("test@test.com", producto, 3));

            // Act
            Optional<Order> resultado = orderRepository.findById(guardado.getId());

            // Assert
            assertThat(resultado).isPresent();
            assertThat(resultado.get().getId()).isEqualTo(guardado.getId());
            assertThat(resultado.get().getItems()).hasSize(1);
            assertThat(resultado.get().getItems().get(0).getQuantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("Debería devolver vacío cuando el id no existe")
        void shouldReturnEmptyWhenNotFound() {
            // Act
            Optional<Order> resultado = orderRepository.findById(999L);

            // Assert
            assertThat(resultado).isEmpty();
        }
    }

    // -------------------------------------------------------
    // findByCustomerEmail
    // -------------------------------------------------------
    @Nested
    @DisplayName("findByCustomerEmail - buscar pedidos de un cliente")
    class FindByCustomerEmailTest {

        @Test
        @DisplayName("Debería devolver todos los pedidos del cliente")
        void shouldReturnAllOrdersForCustomer() {
            // Arrange
            ProductEntity p = guardarProducto("Ratón", BigDecimal.valueOf(25));
            orderRepository.save(crearPedidoDominio("ana@test.com", p, 1));
            orderRepository.save(crearPedidoDominio("ana@test.com", p, 2));
            orderRepository.save(crearPedidoDominio("otro@test.com", p, 1));

            // Act
            List<Order> resultado = orderRepository.findByCustomerEmail("ana@test.com");

            // Assert
            assertThat(resultado).hasSize(2)
                    .extracting(Order::getCustomerEmail)
                    .containsOnly("ana@test.com");
        }

        @Test
        @DisplayName("Debería devolver lista vacía si el cliente no tiene pedidos")
        void shouldReturnEmptyListWhenCustomerHasNoOrders() {
            // Act
            List<Order> resultado = orderRepository.findByCustomerEmail("sinpedidos@test.com");

            // Assert
            assertThat(resultado).isEmpty();
        }
    }

    // -------------------------------------------------------
    // findByStatus
    // -------------------------------------------------------
    @Nested
    @DisplayName("findByStatus - buscar pedidos por estado")
    class FindByStatusTest {

        @Test
        @DisplayName("Debería devolver solo los pedidos con el estado indicado")
        void shouldReturnOnlyOrdersWithGivenStatus() {
            // Arrange
            ProductEntity p = guardarProducto("Teclado", BigDecimal.valueOf(60));
            Order pendiente1 = orderRepository.save(crearPedidoDominio("a@test.com", p, 1));
            Order pendiente2 = orderRepository.save(crearPedidoDominio("b@test.com", p, 1));

            // Confirmamos uno de los pedidos
            pendiente2.confirm();
            orderRepository.save(pendiente2);

            // Act
            List<Order> pedidosPendientes   = orderRepository.findByStatus(Order.OrderStatus.PENDING);
            List<Order> pedidosConfirmados  = orderRepository.findByStatus(Order.OrderStatus.CONFIRMED);

            // Assert
            assertThat(pedidosPendientes).hasSize(1)
                    .extracting(Order::getId)
                    .containsOnly(pendiente1.getId());

            assertThat(pedidosConfirmados).hasSize(1)
                    .extracting(Order::getId)
                    .containsOnly(pendiente2.getId());
        }

        @Test
        @DisplayName("Debería devolver lista vacía si no hay pedidos con ese estado")
        void shouldReturnEmptyWhenNoOrdersWithStatus() {
            // Arrange — creamos pedidos PENDING, no DELIVERED
            ProductEntity p = guardarProducto("USB Hub", BigDecimal.valueOf(20));
            orderRepository.save(crearPedidoDominio("c@test.com", p, 1));

            // Act
            List<Order> resultado = orderRepository.findByStatus(Order.OrderStatus.DELIVERED);

            // Assert
            assertThat(resultado).isEmpty();
        }

        @Test
        @DisplayName("Debería devolver pedidos cancelados correctamente")
        void shouldReturnCancelledOrders() {
            // Arrange
            ProductEntity p = guardarProducto("Webcam", BigDecimal.valueOf(70));
            Order pedido = orderRepository.save(crearPedidoDominio("d@test.com", p, 1));

            pedido.cancel();
            orderRepository.save(pedido);

            // Act
            List<Order> resultado = orderRepository.findByStatus(Order.OrderStatus.CANCELLED);

            // Assert
            assertThat(resultado).hasSize(1);
            assertThat(resultado.get(0).getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);
        }
    }
}



