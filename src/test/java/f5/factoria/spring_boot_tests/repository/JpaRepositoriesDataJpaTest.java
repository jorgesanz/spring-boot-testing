package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.entity.OrderItemEntity;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests con @DataJpaTest para JpaProductRepository y JpaOrderRepository.
 *
 * Demostración de:
 * - @DataJpaTest: carga SOLO la capa de persistencia (JPA + H2)
 * - NO carga Controllers, Services ni componentes web
 * - Auto-configura H2 en memoria y Hibernate
 * - Cada test se ejecuta en transacción que hace rollback automático
 * - Proporciona TestEntityManager para gestionar entidades en tests
 *
 * Diferencia con @SpringBootTest:
 * ┌────────────────────────┬──────────────────────────┐
 * │ @DataJpaTest           │ @SpringBootTest          │
 * ├────────────────────────┼──────────────────────────┤
 * │ Solo JPA + BD          │ Contexto completo        │
 * │ Sin Services/Ctrl      │ Todo cargado             │
 * │ Rollback automático    │ Manual cleanup           │
 * │ TestEntityManager      │ Repositorios inyectados  │
 * │ Muy rápido (~500ms)    │ Lento (~2-5s)            │
 * │ Testea queries JPA     │ Testea todo integrado    │
 * └────────────────────────┴──────────────────────────┘
 */
@DisplayName("Repositorios JPA - Tests con @DataJpaTest")
@DataJpaTest
class JpaRepositoriesDataJpaTest {

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private JpaOrderRepository orderRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
    }

    // -------------------------------------------------------
    // Helper para crear entidades
    // -------------------------------------------------------
    private ProductEntity crearProducto(String name, BigDecimal price, int stock, boolean active) {
        ProductEntity entity = new ProductEntity();
        entity.setName(name);
        entity.setDescription("Descripción de " + name);
        entity.setPrice(price);
        entity.setStock(stock);
        entity.setActive(active);
        return entityManager.persistAndFlush(entity);
    }

    private OrderEntity crearPedido(String email, OrderEntity.OrderStatus status) {
        OrderEntity entity = new OrderEntity();
        entity.setCustomerEmail(email);
        entity.setTotalAmount(BigDecimal.ZERO);
        entity.setStatus(status);
        return entityManager.persistAndFlush(entity);
    }

    // =======================================================
    // JpaProductRepository
    // =======================================================
    @Nested
    @DisplayName("JpaProductRepository")
    class ProductRepositoryTests {

        @Nested
        @DisplayName("findByActive - buscar productos activos")
        class FindByActiveTest {

            @Test
            @DisplayName("Debería retornar solo productos activos")
            void shouldReturnOnlyActiveProducts() {
                // Arrange
                crearProducto("Laptop",  BigDecimal.valueOf(999), 5, true);
                crearProducto("Mouse",   BigDecimal.valueOf(25), 10, true);
                crearProducto("Teclado", BigDecimal.valueOf(80), 3, false);

                // Act
                List<ProductEntity> activos = productRepository.findByActive(true);

                // Assert
                assertThat(activos).hasSize(2)
                        .extracting(ProductEntity::getName)
                        .containsExactlyInAnyOrder("Laptop", "Mouse");
            }

            @Test
            @DisplayName("Debería retornar solo productos inactivos")
            void shouldReturnOnlyInactiveProducts() {
                // Arrange
                crearProducto("Laptop",  BigDecimal.valueOf(999), 5, true);
                crearProducto("Teclado", BigDecimal.valueOf(80), 3, false);
                crearProducto("Monitor", BigDecimal.valueOf(300), 0, false);

                // Act
                List<ProductEntity> inactivos = productRepository.findByActive(false);

                // Assert
                assertThat(inactivos).hasSize(2)
                        .extracting(ProductEntity::getName)
                        .containsExactlyInAnyOrder("Teclado", "Monitor");
            }

            @Test
            @DisplayName("Debería retornar lista vacía cuando no hay productos activos")
            void shouldReturnEmptyWhenNoActiveProducts() {
                // Arrange
                crearProducto("Teclado", BigDecimal.valueOf(80), 3, false);

                // Act
                List<ProductEntity> activos = productRepository.findByActive(true);

                // Assert
                assertThat(activos).isEmpty();
            }
        }

        @Nested
        @DisplayName("findByNameContainingIgnoreCase - búsqueda por nombre")
        class FindByNameContainingIgnoreCaseTest {

            @Test
            @DisplayName("Debería encontrar productos por fragmento de nombre")
            void shouldFindProductsByNameFragment() {
                // Arrange
                crearProducto("Laptop Dell XPS",    BigDecimal.valueOf(1200), 5, true);
                crearProducto("Laptop HP Pavilion",  BigDecimal.valueOf(900), 3, true);
                crearProducto("Monitor Samsung",     BigDecimal.valueOf(300), 8, true);

                // Act
                List<ProductEntity> resultado = productRepository.findByNameContainingIgnoreCase("Laptop");

                // Assert
                assertThat(resultado).hasSize(2)
                        .extracting(ProductEntity::getName)
                        .containsExactlyInAnyOrder("Laptop Dell XPS", "Laptop HP Pavilion");
            }

            @Test
            @DisplayName("Debería ser case-insensitive en la búsqueda")
            void shouldBeCaseInsensitive() {
                // Arrange
                crearProducto("Auriculares Sony", BigDecimal.valueOf(150), 10, true);

                // Act
                List<ProductEntity> resultado = productRepository.findByNameContainingIgnoreCase("auriculares");

                // Assert
                assertThat(resultado).hasSize(1)
                        .extracting(ProductEntity::getName)
                        .contains("Auriculares Sony");
            }

            @Test
            @DisplayName("Debería retornar lista vacía cuando no hay coincidencias")
            void shouldReturnEmptyWhenNoMatches() {
                // Arrange
                crearProducto("Tablet Samsung", BigDecimal.valueOf(400), 5, true);

                // Act
                List<ProductEntity> resultado = productRepository.findByNameContainingIgnoreCase("Proyector");

                // Assert
                assertThat(resultado).isEmpty();
            }
        }

        @Nested
        @DisplayName("CRUD básico - operaciones de JpaRepository")
        class CrudTest {

            @Test
            @DisplayName("Debería persistir un producto y asignarle ID")
            void shouldPersistAndAssignId() {
                // Arrange
                ProductEntity entity = new ProductEntity();
                entity.setName("Monitor 4K");
                entity.setDescription("Monitor UHD");
                entity.setPrice(BigDecimal.valueOf(450));
                entity.setStock(8);
                entity.setActive(true);

                // Act
                ProductEntity saved = productRepository.save(entity);

                // Assert
                assertThat(saved.getId()).isNotNull();
                assertThat(saved.getName()).isEqualTo("Monitor 4K");
            }

            @Test
            @DisplayName("Debería encontrar un producto por ID")
            void shouldFindById() {
                // Arrange
                ProductEntity created = crearProducto("Webcam HD", BigDecimal.valueOf(60), 20, true);

                // Act
                ProductEntity found = productRepository.findById(created.getId()).orElse(null);

                // Assert
                assertThat(found).isNotNull();
                assertThat(found.getName()).isEqualTo("Webcam HD");
                assertThat(found.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(60));
            }

            @Test
            @DisplayName("Debería eliminar un producto por ID")
            void shouldDeleteById() {
                // Arrange
                ProductEntity created = crearProducto("To delete", BigDecimal.TEN, 5, true);
                Long id = created.getId();

                // Act
                productRepository.deleteById(id);
                entityManager.flush();

                // Assert
                assertThat(productRepository.findById(id)).isEmpty();
            }

            @Test
            @DisplayName("Debería contar productos correctamente")
            void shouldCountProducts() {
                // Arrange
                crearProducto("Producto 1", BigDecimal.TEN, 5, true);
                crearProducto("Producto 2", BigDecimal.TEN, 3, true);
                crearProducto("Producto 3", BigDecimal.TEN, 1, false);

                // Act & Assert
                assertThat(productRepository.count()).isEqualTo(3);
            }
        }
    }

    // =======================================================
    // JpaOrderRepository
    // =======================================================
    @Nested
    @DisplayName("JpaOrderRepository")
    class OrderRepositoryTests {

        @Nested
        @DisplayName("findByCustomerEmail - buscar pedidos por email")
        class FindByCustomerEmailTest {

            @Test
            @DisplayName("Debería retornar pedidos del cliente indicado")
            void shouldReturnOrdersForCustomer() {
                // Arrange
                crearPedido("ana@test.com", OrderEntity.OrderStatus.PENDING);
                crearPedido("ana@test.com", OrderEntity.OrderStatus.CONFIRMED);
                crearPedido("bob@test.com", OrderEntity.OrderStatus.PENDING);

                // Act
                List<OrderEntity> resultado = orderRepository.findByCustomerEmail("ana@test.com");

                // Assert
                assertThat(resultado).hasSize(2)
                        .extracting(OrderEntity::getCustomerEmail)
                        .containsOnly("ana@test.com");
            }

            @Test
            @DisplayName("Debería retornar lista vacía si el cliente no tiene pedidos")
            void shouldReturnEmptyWhenNoOrdersForCustomer() {
                // Arrange
                crearPedido("other@test.com", OrderEntity.OrderStatus.PENDING);

                // Act
                List<OrderEntity> resultado = orderRepository.findByCustomerEmail("noexiste@test.com");

                // Assert
                assertThat(resultado).isEmpty();
            }
        }

        @Nested
        @DisplayName("findByStatus - buscar pedidos por estado")
        class FindByStatusTest {

            @Test
            @DisplayName("Debería retornar solo pedidos con el estado indicado")
            void shouldReturnOrdersWithGivenStatus() {
                // Arrange
                crearPedido("a@test.com", OrderEntity.OrderStatus.PENDING);
                crearPedido("b@test.com", OrderEntity.OrderStatus.PENDING);
                crearPedido("c@test.com", OrderEntity.OrderStatus.CONFIRMED);
                crearPedido("d@test.com", OrderEntity.OrderStatus.CANCELLED);

                // Act
                List<OrderEntity> pendientes = orderRepository.findByStatus(OrderEntity.OrderStatus.PENDING);
                List<OrderEntity> confirmados = orderRepository.findByStatus(OrderEntity.OrderStatus.CONFIRMED);
                List<OrderEntity> cancelados = orderRepository.findByStatus(OrderEntity.OrderStatus.CANCELLED);

                // Assert
                assertThat(pendientes).hasSize(2);
                assertThat(confirmados).hasSize(1);
                assertThat(cancelados).hasSize(1);
            }

            @Test
            @DisplayName("Debería retornar lista vacía cuando no hay pedidos con ese estado")
            void shouldReturnEmptyWhenNoOrdersWithStatus() {
                // Arrange
                crearPedido("a@test.com", OrderEntity.OrderStatus.PENDING);

                // Act
                List<OrderEntity> delivered = orderRepository.findByStatus(OrderEntity.OrderStatus.DELIVERED);

                // Assert
                assertThat(delivered).isEmpty();
            }
        }

        @Nested
        @DisplayName("Persistencia con relaciones - Order → OrderItems")
        class CascadePersistenceTest {

            @Test
            @DisplayName("Debería persistir pedido con items en cascada")
            void shouldPersistOrderWithItemsInCascade() {
                // Arrange
                ProductEntity product = crearProducto("Laptop", BigDecimal.valueOf(999), 10, true);

                OrderItemEntity item = new OrderItemEntity();
                item.setProduct(product);
                item.setQuantity(2);
                item.setUnitPrice(product.getPrice());

                OrderEntity order = new OrderEntity();
                order.setCustomerEmail("test@test.com");
                order.setTotalAmount(BigDecimal.valueOf(1998));
                order.setStatus(OrderEntity.OrderStatus.PENDING);
                order.getItems().add(item);
                item.setOrder(order);

                // Act
                OrderEntity saved = entityManager.persistAndFlush(order);

                // Assert
                assertThat(saved.getId()).isNotNull();
                assertThat(saved.getItems()).hasSize(1);
                assertThat(saved.getItems().get(0).getProduct().getName()).isEqualTo("Laptop");
                assertThat(saved.getItems().get(0).getQuantity()).isEqualTo(2);
            }
        }
    }
}


