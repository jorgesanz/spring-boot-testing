package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.controller.dto.ProductResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * Tests con @RestClientTest para ProductRestClient.
 *
 * Demostración de:
 * - @RestClientTest: carga SOLO el RestTemplate/RestClient y su configuración
 * - NO carga Controllers, Services, Repositories ni JPA
 * - Proporciona MockRestServiceServer para simular respuestas del servidor externo
 * - Perfecto para testear clientes HTTP que consumen APIs externas
 * - No necesita servidor real, todo se simula en memoria
 *
 * Diferencia con otros enfoques:
 * ┌────────────────────────┬──────────────────────────┐
 * │ @RestClientTest        │ @SpringBootTest          │
 * ├────────────────────────┼──────────────────────────┤
 * │ Solo RestTemplate      │ Contexto completo        │
 * │ MockRestServiceServer  │ Servidor real o WireMock  │
 * │ Sin BD, sin web        │ Todo cargado             │
 * │ Muy rápido (~200ms)    │ Lento (~2-5s)            │
 * │ Testea clientes HTTP   │ Testea todo integrado    │
 * └────────────────────────┴──────────────────────────┘
 *
 * Caso de uso:
 * - Tu aplicación consume una API externa (ej: proveedor, catálogo externo)
 * - Necesitas verificar que tu cliente HTTP parsea bien las respuestas
 * - Necesitas testear manejo de errores HTTP (404, 500, timeout)
 * - No quieres depender del servicio externo en los tests
 *
 * NOTA: Con @RestClientTest + rootUri, MockRestServiceServer recibe las URIs
 * relativas (sin el rootUri). Por eso usamos requestToUriTemplate() que no
 * pasa por RootUriRequestExpectationManager.
 */
@DisplayName("ProductRestClient - Tests con @RestClientTest")
@RestClientTest(ProductRestClient.class)
class ProductRestClientTest {

    @Autowired
    private ProductRestClient productRestClient;

    @Autowired
    private MockRestServiceServer mockServer;

    // -------------------------------------------------------
    // getProductFromExternalCatalog
    // -------------------------------------------------------
    @Nested
    @DisplayName("getProductFromExternalCatalog - obtener producto por ID")
    class GetProductFromExternalCatalogTest {

        @Test
        @DisplayName("Debería obtener un producto del catálogo externo por ID")
        void shouldGetProductById() {
            // Arrange — simulamos la respuesta del servidor externo
            String responseJson = """
                    {
                        "id": 1,
                        "name": "Laptop Dell XPS",
                        "description": "Laptop profesional 16 pulgadas",
                        "price": 1299.99,
                        "stock": 15,
                        "active": true
                    }
                    """;

            mockServer.expect(requestToUriTemplate("/api/products/{id}", 1L))
                    .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

            // Act
            ProductResponse product = productRestClient.getProductFromExternalCatalog(1L);

            // Assert
            assertThat(product).isNotNull();
            assertThat(product.id()).isEqualTo(1L);
            assertThat(product.name()).isEqualTo("Laptop Dell XPS");
            assertThat(product.description()).isEqualTo("Laptop profesional 16 pulgadas");
            assertThat(product.price()).isEqualByComparingTo(BigDecimal.valueOf(1299.99));
            assertThat(product.stock()).isEqualTo(15);
            assertThat(product.active()).isTrue();

            // Verify — verificar que se hizo la petición esperada
            mockServer.verify();
        }

        @Test
        @DisplayName("Debería manejar producto con precio alto")
        void shouldHandleProductWithHighPrice() {
            // Arrange
            String responseJson = """
                    {
                        "id": 42,
                        "name": "Servidor Enterprise",
                        "description": "Servidor rack profesional",
                        "price": 15999.99,
                        "stock": 2,
                        "active": true
                    }
                    """;

            mockServer.expect(requestToUriTemplate("/api/products/{id}", 42L))
                    .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

            // Act
            ProductResponse product = productRestClient.getProductFromExternalCatalog(42L);

            // Assert
            assertThat(product.name()).isEqualTo("Servidor Enterprise");
            assertThat(product.price()).isEqualByComparingTo(BigDecimal.valueOf(15999.99));
            mockServer.verify();
        }
    }

    // -------------------------------------------------------
    // getAllProductsFromExternalCatalog
    // -------------------------------------------------------
    @Nested
    @DisplayName("getAllProductsFromExternalCatalog - obtener todos los productos")
    class GetAllProductsFromExternalCatalogTest {

        @Test
        @DisplayName("Debería obtener todos los productos del catálogo externo")
        void shouldGetAllProducts() {
            // Arrange
            String responseJson = """
                    [
                        {
                            "id": 1,
                            "name": "Laptop",
                            "description": "Laptop gaming",
                            "price": 999.99,
                            "stock": 10,
                            "active": true
                        },
                        {
                            "id": 2,
                            "name": "Mouse",
                            "description": "Mouse inalámbrico",
                            "price": 29.99,
                            "stock": 50,
                            "active": true
                        },
                        {
                            "id": 3,
                            "name": "Teclado",
                            "description": "Teclado mecánico",
                            "price": 79.99,
                            "stock": 25,
                            "active": true
                        }
                    ]
                    """;

            mockServer.expect(requestToUriTemplate("/api/products"))
                    .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

            // Act
            List<ProductResponse> products = productRestClient.getAllProductsFromExternalCatalog();

            // Assert
            assertThat(products).hasSize(3);
            assertThat(products).extracting(ProductResponse::name)
                    .containsExactly("Laptop", "Mouse", "Teclado");
            assertThat(products).extracting(ProductResponse::price)
                    .containsExactly(
                            BigDecimal.valueOf(999.99),
                            BigDecimal.valueOf(29.99),
                            BigDecimal.valueOf(79.99));

            mockServer.verify();
        }

        @Test
        @DisplayName("Debería retornar lista vacía cuando el catálogo externo está vacío")
        void shouldReturnEmptyListWhenCatalogEmpty() {
            // Arrange
            mockServer.expect(requestToUriTemplate("/api/products"))
                    .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

            // Act
            List<ProductResponse> products = productRestClient.getAllProductsFromExternalCatalog();

            // Assert
            assertThat(products).isEmpty();
            mockServer.verify();
        }
    }

    // -------------------------------------------------------
    // searchExternalProducts
    // -------------------------------------------------------
    @Nested
    @DisplayName("searchExternalProducts - buscar productos en catálogo externo")
    class SearchExternalProductsTest {

        @Test
        @DisplayName("Debería buscar productos por query en el catálogo externo")
        void shouldSearchProductsByQuery() {
            // Arrange
            String responseJson = """
                    [
                        {
                            "id": 1,
                            "name": "Laptop Dell XPS",
                            "description": "Laptop profesional",
                            "price": 1299.99,
                            "stock": 5,
                            "active": true
                        },
                        {
                            "id": 4,
                            "name": "Laptop HP Pavilion",
                            "description": "Laptop multimedia",
                            "price": 899.99,
                            "stock": 8,
                            "active": true
                        }
                    ]
                    """;

            mockServer.expect(requestToUriTemplate("/api/products/search?query={query}", "Laptop"))
                    .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

            // Act
            List<ProductResponse> products = productRestClient.searchExternalProducts("Laptop");

            // Assert
            assertThat(products).hasSize(2);
            assertThat(products).extracting(ProductResponse::name)
                    .containsExactly("Laptop Dell XPS", "Laptop HP Pavilion");
            assertThat(products).allSatisfy(p ->
                    assertThat(p.name()).containsIgnoringCase("laptop"));

            mockServer.verify();
        }

        @Test
        @DisplayName("Debería retornar lista vacía cuando no hay coincidencias en catálogo externo")
        void shouldReturnEmptyWhenNoMatchesInExternalCatalog() {
            // Arrange
            mockServer.expect(requestToUriTemplate("/api/products/search?query={query}", "Proyector"))
                    .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

            // Act
            List<ProductResponse> products = productRestClient.searchExternalProducts("Proyector");

            // Assert
            assertThat(products).isEmpty();
            mockServer.verify();
        }
    }
}
