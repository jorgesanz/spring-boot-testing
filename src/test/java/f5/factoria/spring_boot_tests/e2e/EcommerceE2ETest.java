package f5.factoria.spring_boot_tests.e2e;

import f5.factoria.spring_boot_tests.controller.dto.CreateOrderItemRequest;
import f5.factoria.spring_boot_tests.controller.dto.CreateOrderRequest;
import f5.factoria.spring_boot_tests.controller.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.repository.JpaOrderRepository;
import f5.factoria.spring_boot_tests.repository.JpaProductRepository;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;

import static io.restassured.RestAssured.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;

/**
 * Tests End-to-End con H2 en memoria.
 *
 * Demostración de:
 * - @SpringBootTest con servidor real en puerto aleatorio
 * - H2 como base de datos en memoria para tests E2E
 * - RestAssured para tests HTTP completos
 * - Flujos de negocio completos
 */
@DisplayName("E2E Tests con H2 - Flujos completos")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.error.include-message=always"
})
class EcommerceE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private JpaOrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost:" + port;
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Nested
    @DisplayName("Flujo completo de e-commerce")
    class CompleteEcommerceFlowTest {

        @Test
        @DisplayName("Debería completar un flujo de compra end-to-end")
        void shouldCompleteFullPurchaseFlow() {
            // 1. Crear productos
            CreateProductRequest laptopRequest = new CreateProductRequest(
                    "MacBook Pro",
                    "Laptop profesional de Apple",
                    BigDecimal.valueOf(1999.99),
                    5
            );

            Response createLaptopResponse = given()
                    .contentType("application/json")
                    .body(laptopRequest)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long laptopId = createLaptopResponse.jsonPath().getLong("id");
            assertThat(laptopId).isNotNull().isPositive();

            // 2. Crear más productos
            CreateProductRequest mouseRequest = new CreateProductRequest(
                    "Magic Mouse",
                    "Mouse inalámbrico de Apple",
                    BigDecimal.valueOf(79.99),
                    20
            );

            Response createMouseResponse = given()
                    .contentType("application/json")
                    .body(mouseRequest)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long mouseId = createMouseResponse.jsonPath().getLong("id");
            assertThat(mouseId).isNotNull().isPositive();

            // 3. Verificar que los productos están disponibles
            given()
                    .when()
                    .get("/api/products")
                    .then()
                    .statusCode(200)
                    .body("$", hasSize(greaterThanOrEqualTo(2)))
                    .body("name", hasItems("MacBook Pro", "Magic Mouse"));

            // 4. Buscar productos
            given()
                    .param("query", "Magic")
                    .when()
                    .get("/api/products/search")
                    .then()
                    .statusCode(200)
                    .body("$", hasSize(1))
                    .body("name[0]", equalTo("Magic Mouse"));

            // 5. Crear un pedido con múltiples artículos
            CreateOrderRequest orderRequest = new CreateOrderRequest(
                    "john@example.com",
                    List.of(
                            new CreateOrderItemRequest(laptopId, 1),
                            new CreateOrderItemRequest(mouseId, 2)
                    )
            );

            Response createOrderResponse = given()
                    .contentType("application/json")
                    .body(orderRequest)
                    .when()
                    .post("/api/orders")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long orderId = createOrderResponse.jsonPath().getLong("id");
            assertThat(orderId).isNotNull().isPositive();

            BigDecimal expectedTotal = new BigDecimal("1999.99")
                    .add(new BigDecimal("79.99").multiply(new BigDecimal("2")));

            given()
                    .when()
                    .get("/api/orders/" + orderId)
                    .then()
                    .statusCode(200)
                    .body("status", equalTo("PENDING"))
                    .body("items", hasSize(2))
                    .body("totalAmount.toString()", equalTo(expectedTotal.toPlainString()))
                    .body("customerEmail", equalTo("john@example.com"));

            // 6. Confirmar el pedido
            given()
                    .when()
                    .post("/api/orders/" + orderId + "/confirm")
                    .then()
                    .statusCode(200)
                    .body("status", equalTo("CONFIRMED"));

            // 7. Verificar que el stock se decrementó
            given()
                    .when()
                    .get("/api/products/" + laptopId)
                    .then()
                    .statusCode(200)
                    .body("stock", equalTo(4)); // 5 - 1

            given()
                    .when()
                    .get("/api/products/" + mouseId)
                    .then()
                    .statusCode(200)
                    .body("stock", equalTo(18)); // 20 - 2

            // 8. Obtener pedidos por cliente
            given()
                    .when()
                    .get("/api/orders/customer/john@example.com")
                    .then()
                    .statusCode(200)
                    .body("$", hasSize(greaterThanOrEqualTo(1)));

            // 9. Obtener pedidos por estado
            given()
                    .when()
                    .get("/api/orders/status/CONFIRMED")
                    .then()
                    .statusCode(200)
                    .body("$", hasSize(greaterThanOrEqualTo(1)));
        }
    }

    @Nested
    @DisplayName("Escenarios de error end-to-end")
    class ErrorScenariosE2ETest {

        @Test
        @DisplayName("No debería permitir crear pedido con stock insuficiente")
        void shouldNotAllowInsufficientStockOrder() {
            // 1. Crear producto con poco stock
            CreateProductRequest request = new CreateProductRequest(
                    "Expensive Laptop",
                    "Very expensive",
                    BigDecimal.valueOf(2999.99),
                    2 // Solo 2 unidades
            );

            Response productResponse = given()
                    .contentType("application/json")
                    .body(request)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long productId = productResponse.jsonPath().getLong("id");

            // 2. Intentar crear pedido con más cantidad que stock
            CreateOrderRequest orderRequest = new CreateOrderRequest(
                    "customer@example.com",
                    List.of(new CreateOrderItemRequest(productId, 5))
            );

            given()
                    .contentType("application/json")
                    .body(orderRequest)
                    .when()
                    .post("/api/orders")
                    .then()
                    .statusCode(409) // Conflict
                    .body("message", containsString("Stock insuficiente"));
        }

        @Test
        @DisplayName("No debería permitir crear pedido con email inválido")
        void shouldNotAllowInvalidEmailOrder() {
            // 1. Crear producto
            CreateProductRequest productRequest = new CreateProductRequest(
                    "Test Product",
                    "Test",
                    BigDecimal.valueOf(100),
                    10
            );

            Response productResponse = given()
                    .contentType("application/json")
                    .body(productRequest)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long productId = productResponse.jsonPath().getLong("id");

            // 2. Intentar crear pedido con email inválido
            CreateOrderRequest orderRequest = new CreateOrderRequest(
                    "invalidemail",
                    List.of(new CreateOrderItemRequest(productId, 1))
            );

            given()
                    .contentType("application/json")
                    .body(orderRequest)
                    .when()
                    .post("/api/orders")
                    .then()
                    .statusCode(400) // Bad Request
                    .body("message", containsString("email"));
        }

        @Test
        @DisplayName("No debería permitir crear producto con datos inválidos")
        void shouldNotAllowInvalidProductData() {
            CreateProductRequest request = new CreateProductRequest(
                    "Product",
                    "Description",
                    BigDecimal.valueOf(-100), // Precio negativo
                    10
            );

            given()
                    .contentType("application/json")
                    .body(request)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(400)
                    .body("message", containsString("precio"));
        }
    }

    @Nested
    @DisplayName("Tests de persistencia en H2")
    class PersistenceTest {

        @Test
        @DisplayName("Los datos deberían persistir en H2 entre operaciones")
        void shouldPersistDataInH2() {
            // 1. Crear producto
            CreateProductRequest request = new CreateProductRequest(
                    "Persistent Product",
                    "Should persist",
                    BigDecimal.valueOf(99.99),
                    10
            );

            Response response = given()
                    .contentType("application/json")
                    .body(request)
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            Long productId = response.jsonPath().getLong("id");

            // 2. Verificar que persiste
            given()
                    .when()
                    .get("/api/products/" + productId)
                    .then()
                    .statusCode(200)
                    .body("id", equalTo(productId.intValue()))
                    .body("name", equalTo("Persistent Product"));

            // 3. Actualizar producto
            CreateProductRequest updateRequest = new CreateProductRequest(
                    "Updated Product",
                    "Updated description",
                    BigDecimal.valueOf(199.99),
                    5
            );

            given()
                    .contentType("application/json")
                    .body(updateRequest)
                    .when()
                    .put("/api/products/" + productId)
                    .then()
                    .statusCode(200)
                    .body("name", equalTo("Updated Product"));

            // 4. Verificar que la actualización persistió
            given()
                    .when()
                    .get("/api/products/" + productId)
                    .then()
                    .statusCode(200)
                    .body("name", equalTo("Updated Product"))
                    .body("price.toString()", equalTo("199.99"))
                    .body("stock", equalTo(5));
        }
    }
}

