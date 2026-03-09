package f5.factoria.spring_boot_tests.controller;

import f5.factoria.spring_boot_tests.controller.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para ProductController.
 *
 * Demostración de:
 * - @SpringBootTest con MockMvc para tests de controller
 * - Tests HTTP completos sin levantar servidor
 * - Validación de respuestas JSON
 * - Tests de casos de error
 */
@DisplayName("ProductController - Tests de Integración")
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.url=jdbc:h2:mem:testdb"
})
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    private ProductEntity save(String name, String desc, BigDecimal price, int stock, boolean active) {
        ProductEntity e = new ProductEntity();
        e.setName(name); e.setDescription(desc); e.setPrice(price); e.setStock(stock); e.setActive(active);
        return productRepository.save(e);
    }

    @Nested
    @DisplayName("POST /api/products")
    class CreateProductEndpointTest {

        @Test
        @DisplayName("Debería crear un producto correctamente")
        void shouldCreateProductSuccessfully() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Laptop Gaming", "Laptop de gaming con GPU RTX", BigDecimal.valueOf(1599.99), 3);

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.name").value("Laptop Gaming"))
                    .andExpect(jsonPath("$.price").value(1599.99))
                    .andExpect(jsonPath("$.stock").value(3))
                    .andExpect(jsonPath("$.active").value(true));
        }

        @Test
        @DisplayName("Debería fallar con precio negativo")
        void shouldFailWithNegativePrice() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest("Product", "Desc", BigDecimal.valueOf(-100), 5);

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("El precio debe ser mayor a 0"));
        }

        @Test
        @DisplayName("Debería fallar con nombre vacío")
        void shouldFailWithEmptyName() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest("", "Desc", BigDecimal.valueOf(100), 5);

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("El nombre del producto no puede estar vacío"));
        }
    }

    @Nested
    @DisplayName("GET /api/products/{id}")
    class GetProductEndpointTest {

        @Test
        @DisplayName("Debería obtener un producto existente")
        void shouldGetExistingProduct() throws Exception {
            // Arrange
            ProductEntity product = save("Test Product", "Test Description", BigDecimal.valueOf(99.99), 10, true);

            // Act & Assert
            mockMvc.perform(get("/api/products/" + product.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(product.getId()))
                    .andExpect(jsonPath("$.name").value("Test Product"))
                    .andExpect(jsonPath("$.price").value(99.99));
        }

        @Test
        @DisplayName("Debería retornar error para producto inexistente")
        void shouldReturn404ForNonExistentProduct() throws Exception {
            // Act & Assert
            mockMvc.perform(get("/api/products/999999"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Producto no encontrado con id: 999999"));
        }
    }

    @Nested
    @DisplayName("GET /api/products")
    class GetAvailableProductsEndpointTest {

        @Test
        @DisplayName("Debería retornar solo productos disponibles")
        void shouldReturnOnlyAvailableProducts() throws Exception {
            // Arrange
            save("Laptop", "d", BigDecimal.TEN, 5, true);
            save("Mouse",  "d", BigDecimal.TEN, 0, true);  // sin stock
            save("Monitor","d", BigDecimal.TEN, 3, true);

            // Act & Assert
            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].name", containsInAnyOrder("Laptop", "Monitor")));
        }
    }

    @Nested
    @DisplayName("GET /api/products/search")
    class SearchProductsEndpointTest {

        @Test
        @DisplayName("Debería buscar productos por nombre")
        void shouldSearchProducts() throws Exception {
            // Arrange
            save("Laptop Dell", "d", BigDecimal.TEN, 5, true);
            save("Laptop HP",   "d", BigDecimal.TEN, 3, true);
            save("Mouse",       "d", BigDecimal.TEN, 10, true);

            // Act & Assert
            mockMvc.perform(get("/api/products/search").param("query", "Laptop"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].name", containsInAnyOrder("Laptop Dell", "Laptop HP")));
        }
    }

    @Nested
    @DisplayName("PUT /api/products/{id}")
    class UpdateProductEndpointTest {

        @Test
        @DisplayName("Debería actualizar un producto")
        void shouldUpdateProduct() throws Exception {
            // Arrange
            ProductEntity product = save("Old Name", "Old Description", BigDecimal.valueOf(100), 5, true);
            CreateProductRequest updateRequest = new CreateProductRequest(
                    "New Name", "New Description", BigDecimal.valueOf(200), 10);

            // Act & Assert
            mockMvc.perform(put("/api/products/" + product.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("New Name"))
                    .andExpect(jsonPath("$.price").value(200));
        }
    }

    @Nested
    @DisplayName("DELETE /api/products/{id}")
    class DeleteProductEndpointTest {

        @Test
        @DisplayName("Debería eliminar un producto")
        void shouldDeleteProduct() throws Exception {
            // Arrange
            ProductEntity product = save("To delete", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            mockMvc.perform(delete("/api/products/" + product.getId()))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/api/products/" + product.getId()))
                    .andExpect(status().isBadRequest());
        }
    }
}

