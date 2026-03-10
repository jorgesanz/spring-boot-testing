package f5.factoria.spring_boot_tests.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import f5.factoria.spring_boot_tests.controller.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.controller.dto.ProductResponse;
import f5.factoria.spring_boot_tests.controller.mapper.ProductMapper;
import f5.factoria.spring_boot_tests.service.ProductService;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests con @WebMvcTest para ProductController.
 *
 * Demostración de:
 * - @WebMvcTest: carga SOLO la capa web (Controller + filtros + converters)
 * - NO carga Services, Repositories, ni JPA
 * - Usa @MockBean para mockear las dependencias del controller
 * - Mucho más rápido que @SpringBootTest + @AutoConfigureMockMvc
 * - Ideal para testear: rutas, status codes, serialización JSON, validación de requests
 *
 * Diferencia con @SpringBootTest:
 * ┌──────────────────────┬──────────────────────────┐
 * │ @WebMvcTest          │ @SpringBootTest          │
 * ├──────────────────────┼──────────────────────────┤
 * │ Solo capa web        │ Contexto completo        │
 * │ Mocks para servicios │ Beans reales             │
 * │ Sin BD               │ Con BD (H2)              │
 * │ Muy rápido (~200ms)  │ Lento (~2-5s)            │
 * │ Testea controller    │ Testea todo integrado    │
 * └──────────────────────┴──────────────────────────┘
 */
@DisplayName("ProductController - Tests con @WebMvcTest")
@WebMvcTest(ProductController.class)
class ProductControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @MockBean
    private ProductMapper productMapper;

    // -------------------------------------------------------
    // POST /api/products
    // -------------------------------------------------------
    @Nested
    @DisplayName("POST /api/products")
    class CreateProductEndpointTest {

        @Test
        @DisplayName("Debería retornar 201 Created cuando el producto se crea correctamente")
        void shouldReturn201WhenProductCreatedSuccessfully() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Laptop Gaming", "GPU RTX 4090", BigDecimal.valueOf(1599.99), 3);

            Product domain = new Product(null, "Laptop Gaming", "GPU RTX 4090",
                    BigDecimal.valueOf(1599.99), 3, true);
            Product saved = new Product(1L, "Laptop Gaming", "GPU RTX 4090",
                    BigDecimal.valueOf(1599.99), 3, true);
            ProductResponse response = new ProductResponse(1L, "Laptop Gaming", "GPU RTX 4090",
                    BigDecimal.valueOf(1599.99), 3, true);

            when(productMapper.toDomain(any(CreateProductRequest.class))).thenReturn(domain);
            when(productService.createProduct(any(Product.class))).thenReturn(saved);
            when(productMapper.toResponse(any(Product.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Laptop Gaming"))
                    .andExpect(jsonPath("$.price").value(1599.99));

            verify(productService).createProduct(any(Product.class));
            verify(productMapper).toDomain(any(CreateProductRequest.class));
        }

        @Test
        @DisplayName("Debería retornar 400 cuando el servicio lanza IllegalArgumentException")
        void shouldReturn400WhenServiceThrowsIllegalArgument() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "", "Desc", BigDecimal.valueOf(100), 5);

            when(productMapper.toDomain(any(CreateProductRequest.class)))
                    .thenReturn(new Product(null, "", "Desc", BigDecimal.valueOf(100), 5, true));
            when(productService.createProduct(any(Product.class)))
                    .thenThrow(new IllegalArgumentException("El nombre del producto no puede estar vacío"));

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("El nombre del producto no puede estar vacío"));
        }

        @Test
        @DisplayName("Debería retornar 400 cuando el precio es negativo")
        void shouldReturn400WhenNegativePrice() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Product", "Desc", BigDecimal.valueOf(-100), 5);

            when(productMapper.toDomain(any(CreateProductRequest.class)))
                    .thenReturn(new Product(null, "Product", "Desc", BigDecimal.valueOf(-100), 5, true));
            when(productService.createProduct(any(Product.class)))
                    .thenThrow(new IllegalArgumentException("El precio debe ser mayor a 0"));

            // Act & Assert
            mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("El precio debe ser mayor a 0"));
        }
    }

    // -------------------------------------------------------
    // GET /api/products/{id}
    // -------------------------------------------------------
    @Nested
    @DisplayName("GET /api/products/{id}")
    class GetProductEndpointTest {

        @Test
        @DisplayName("Debería retornar 200 cuando el producto existe")
        void shouldReturn200WhenProductExists() throws Exception {
            // Arrange
            Product product = new Product(1L, "Test Product", "Test Description",
                    BigDecimal.valueOf(99.99), 10, true);
            ProductResponse response = new ProductResponse(1L, "Test Product", "Test Description",
                    BigDecimal.valueOf(99.99), 10, true);

            when(productService.getProduct(1L)).thenReturn(product);
            when(productMapper.toResponse(any(Product.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(get("/api/products/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Test Product"))
                    .andExpect(jsonPath("$.price").value(99.99));

            verify(productService).getProduct(1L);
        }

        @Test
        @DisplayName("Debería retornar 400 cuando el producto no existe")
        void shouldReturn400WhenProductNotFound() throws Exception {
            // Arrange
            when(productService.getProduct(999L))
                    .thenThrow(new IllegalArgumentException("Producto no encontrado con id: 999"));

            // Act & Assert
            mockMvc.perform(get("/api/products/999"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Producto no encontrado con id: 999"));
        }
    }

    // -------------------------------------------------------
    // GET /api/products
    // -------------------------------------------------------
    @Nested
    @DisplayName("GET /api/products")
    class GetAvailableProductsEndpointTest {

        @Test
        @DisplayName("Debería retornar 200 con lista de productos disponibles")
        void shouldReturn200WithAvailableProducts() throws Exception {
            // Arrange
            List<Product> products = List.of(
                    new Product(1L, "Laptop", "d", BigDecimal.TEN, 5, true),
                    new Product(2L, "Monitor", "d", BigDecimal.TEN, 3, true));
            List<ProductResponse> responses = List.of(
                    new ProductResponse(1L, "Laptop", "d", BigDecimal.TEN, 5, true),
                    new ProductResponse(2L, "Monitor", "d", BigDecimal.TEN, 3, true));

            when(productService.getAvailableProducts()).thenReturn(products);
            when(productMapper.toResponseList(anyList())).thenReturn(responses);

            // Act & Assert
            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].name").value("Laptop"))
                    .andExpect(jsonPath("$[1].name").value("Monitor"));

            verify(productService).getAvailableProducts();
        }
    }

    // -------------------------------------------------------
    // GET /api/products/search
    // -------------------------------------------------------
    @Nested
    @DisplayName("GET /api/products/search")
    class SearchProductsEndpointTest {

        @Test
        @DisplayName("Debería retornar 200 con resultados de búsqueda")
        void shouldReturn200WithSearchResults() throws Exception {
            // Arrange
            List<Product> results = List.of(
                    new Product(1L, "Laptop Dell", "d", BigDecimal.TEN, 5, true),
                    new Product(2L, "Laptop HP", "d", BigDecimal.TEN, 3, true));
            List<ProductResponse> responses = List.of(
                    new ProductResponse(1L, "Laptop Dell", "d", BigDecimal.TEN, 5, true),
                    new ProductResponse(2L, "Laptop HP", "d", BigDecimal.TEN, 3, true));

            when(productService.searchProducts("Laptop")).thenReturn(results);
            when(productMapper.toResponseList(anyList())).thenReturn(responses);

            // Act & Assert
            mockMvc.perform(get("/api/products/search").param("query", "Laptop"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].name").value("Laptop Dell"));

            verify(productService).searchProducts("Laptop");
        }

        @Test
        @DisplayName("Debería retornar 400 con búsqueda vacía")
        void shouldReturn400WithEmptySearch() throws Exception {
            // Arrange
            when(productService.searchProducts(""))
                    .thenThrow(new IllegalArgumentException("El término de búsqueda no puede estar vacío"));

            // Act & Assert
            mockMvc.perform(get("/api/products/search").param("query", ""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("El término de búsqueda no puede estar vacío"));
        }
    }

    // -------------------------------------------------------
    // PUT /api/products/{id}
    // -------------------------------------------------------
    @Nested
    @DisplayName("PUT /api/products/{id}")
    class UpdateProductEndpointTest {

        @Test
        @DisplayName("Debería retornar 200 cuando el producto se actualiza")
        void shouldReturn200WhenProductUpdated() throws Exception {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "New Name", "New Desc", BigDecimal.valueOf(200), 10);
            Product domain = new Product(null, "New Name", "New Desc",
                    BigDecimal.valueOf(200), 10, true);
            Product updated = new Product(1L, "New Name", "New Desc",
                    BigDecimal.valueOf(200), 10, true);
            ProductResponse response = new ProductResponse(1L, "New Name", "New Desc",
                    BigDecimal.valueOf(200), 10, true);

            when(productMapper.toDomain(any(CreateProductRequest.class))).thenReturn(domain);
            when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(updated);
            when(productMapper.toResponse(any(Product.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(put("/api/products/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("New Name"))
                    .andExpect(jsonPath("$.price").value(200));

            verify(productService).updateProduct(eq(1L), any(Product.class));
        }
    }

    // -------------------------------------------------------
    // DELETE /api/products/{id}
    // -------------------------------------------------------
    @Nested
    @DisplayName("DELETE /api/products/{id}")
    class DeleteProductEndpointTest {

        @Test
        @DisplayName("Debería retornar 204 cuando el producto se elimina")
        void shouldReturn204WhenProductDeleted() throws Exception {
            // Arrange
            doNothing().when(productService).deleteProduct(1L);

            // Act & Assert
            mockMvc.perform(delete("/api/products/1"))
                    .andExpect(status().isNoContent());

            verify(productService).deleteProduct(1L);
        }

        @Test
        @DisplayName("Debería retornar 400 cuando el producto a eliminar no existe")
        void shouldReturn400WhenProductToDeleteNotFound() throws Exception {
            // Arrange
            doThrow(new IllegalArgumentException("Producto no encontrado con id: 999"))
                    .when(productService).deleteProduct(999L);

            // Act & Assert
            mockMvc.perform(delete("/api/products/999"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Producto no encontrado con id: 999"));
        }
    }
}

