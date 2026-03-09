package f5.factoria.spring_boot_tests.controller;

import f5.factoria.spring_boot_tests.controller.dto.CreateOrderItemRequest;
import f5.factoria.spring_boot_tests.controller.dto.CreateOrderRequest;
import f5.factoria.spring_boot_tests.repository.entity.OrderEntity;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
import f5.factoria.spring_boot_tests.repository.JpaOrderRepository;
import f5.factoria.spring_boot_tests.repository.JpaProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para OrderController.
 *
 * Demostración de:
 * - Tests end-to-end completos
 * - Validación de transacciones
 * - Tests de máquinas de estado
 * - Tests de relaciones entre entidades
 */
@DisplayName("OrderController - Tests de Integración")
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.url=jdbc:h2:mem:testdb"
})
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private JpaOrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    private ProductEntity saveProduct(String name, BigDecimal price, int stock, boolean active) {
        ProductEntity e = new ProductEntity();
        e.setName(name); e.setDescription("desc"); e.setPrice(price); e.setStock(stock); e.setActive(active);
        return productRepository.save(e);
    }

    private OrderEntity saveOrder(String email, OrderEntity.OrderStatus status) {
        OrderEntity e = new OrderEntity();
        e.setCustomerEmail(email);
        e.setTotalAmount(BigDecimal.TEN);
        e.setStatus(status);
        return orderRepository.save(e);
    }

    @Nested
    @DisplayName("POST /api/orders")
    class CreateOrderEndpointTest {

        @Test
        @DisplayName("Debería crear un pedido exitosamente")
        void shouldCreateOrderSuccessfully() throws Exception {
            // Arrange
            ProductEntity product = saveProduct("Laptop", BigDecimal.valueOf(999.99), 10, true);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(new CreateOrderItemRequest(product.getId(), 2)));

            // Act & Assert
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
                    .andExpect(jsonPath("$.items", hasSize(1)))
                    .andExpect(jsonPath("$.totalAmount").value(1999.98))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }

        @Test
        @DisplayName("Debería fallar con email inválido")
        void shouldFailWithInvalidEmail() throws Exception {
            // Arrange
            ProductEntity product = saveProduct("Laptop", BigDecimal.valueOf(999.99), 10, true);
            CreateOrderRequest request = new CreateOrderRequest(
                    "invalidemail",
                    List.of(new CreateOrderItemRequest(product.getId(), 1)));

            // Act & Assert
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", is("El email del cliente no es válido")));
        }

        @Test
        @DisplayName("Debería fallar con stock insuficiente")
        void shouldFailWithInsufficientStock() throws Exception {
            // Arrange
            ProductEntity product = saveProduct("Laptop", BigDecimal.valueOf(999.99), 2, true);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(new CreateOrderItemRequest(product.getId(), 5)));

            // Act & Assert
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message", containsString("Stock insuficiente")));
        }

        @Test
        @DisplayName("Debería fallar con producto no disponible")
        void shouldFailWithUnavailableProduct() throws Exception {
            // Arrange
            ProductEntity product = saveProduct("Laptop", BigDecimal.valueOf(999.99), 10, false);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(new CreateOrderItemRequest(product.getId(), 1)));

            // Act & Assert
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("El producto Laptop no está disponible"));
        }

        @Test
        @DisplayName("Debería crear pedido con múltiples artículos")
        void shouldCreateOrderWithMultipleItems() throws Exception {
            // Arrange
            ProductEntity laptop = saveProduct("Laptop", BigDecimal.valueOf(999.99), 10, true);
            ProductEntity mouse  = saveProduct("Mouse",  BigDecimal.valueOf(29.99),  50, true);
            CreateOrderRequest request = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(new CreateOrderItemRequest(laptop.getId(), 1),
                            new CreateOrderItemRequest(mouse.getId(), 2)));

            // Act & Assert
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.items", hasSize(2)))
                    // Total: 999.99 + (29.99 * 2) = 1059.97
                    .andExpect(jsonPath("$.totalAmount").value(1059.97));
        }
    }

    @Nested
    @DisplayName("GET /api/orders/{id}")
    class GetOrderEndpointTest {

        @Test
        @DisplayName("Debería obtener un pedido existente")
        void shouldGetExistingOrder() throws Exception {
            // Arrange
            OrderEntity order = saveOrder("customer@example.com", OrderEntity.OrderStatus.PENDING);

            // Act & Assert
            mockMvc.perform(get("/api/orders/" + order.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(order.getId()))
                    .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }
    }

    @Nested
    @DisplayName("GET /api/orders/customer/{email}")
    class GetOrdersByCustomerEndpointTest {

        @Test
        @DisplayName("Debería obtener pedidos por email de cliente")
        void shouldGetOrdersByCustomer() throws Exception {
            // Arrange
            saveOrder("customer1@example.com", OrderEntity.OrderStatus.PENDING);
            saveOrder("customer1@example.com", OrderEntity.OrderStatus.CONFIRMED);
            saveOrder("customer2@example.com", OrderEntity.OrderStatus.PENDING);

            // Act & Assert
            mockMvc.perform(get("/api/orders/customer/customer1@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)));
        }
    }

    @Nested
    @DisplayName("GET /api/orders/status/{status}")
    class GetOrdersByStatusEndpointTest {

        @Test
        @DisplayName("Debería obtener pedidos por estado")
        void shouldGetOrdersByStatus() throws Exception {
            // Arrange
            saveOrder("customer1@example.com", OrderEntity.OrderStatus.PENDING);
            saveOrder("customer2@example.com", OrderEntity.OrderStatus.PENDING);
            saveOrder("customer3@example.com", OrderEntity.OrderStatus.CONFIRMED);

            // Act & Assert
            mockMvc.perform(get("/api/orders/status/PENDING"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)));
        }
    }

    @Nested
    @DisplayName("POST /api/orders/{id}/confirm")
    class ConfirmOrderEndpointTest {

        @Test
        @DisplayName("Debería confirmar un pedido")
        void shouldConfirmOrder() throws Exception {
            // Arrange
            OrderEntity order = saveOrder("customer@example.com", OrderEntity.OrderStatus.PENDING);

            // Act & Assert
            mockMvc.perform(post("/api/orders/" + order.getId() + "/confirm"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONFIRMED"));
        }

        @Test
        @DisplayName("Debería fallar al confirmar un pedido ya confirmado")
        void shouldFailConfirmingAlreadyConfirmedOrder() throws Exception {
            // Arrange
            OrderEntity order = saveOrder("customer@example.com", OrderEntity.OrderStatus.CONFIRMED);

            // Act & Assert
            mockMvc.perform(post("/api/orders/" + order.getId() + "/confirm"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message", containsString("Solo los pedidos pendientes")));
        }
    }

    @Nested
    @DisplayName("POST /api/orders/{id}/cancel")
    class CancelOrderEndpointTest {

        @Test
        @DisplayName("Debería cancelar un pedido")
        void shouldCancelOrder() throws Exception {
            // Arrange
            OrderEntity order = saveOrder("customer@example.com", OrderEntity.OrderStatus.PENDING);

            // Act & Assert
            mockMvc.perform(post("/api/orders/" + order.getId() + "/cancel"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CANCELLED"));
        }
    }
}

