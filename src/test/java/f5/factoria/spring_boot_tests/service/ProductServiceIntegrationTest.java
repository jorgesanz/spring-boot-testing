package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.repository.JpaProductRepository;
import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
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

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para ProductService con H2.
 * Usa @SpringBootTest para que Spring Boot levante todo el contexto,
 * incluyendo los beans de MapStruct generados en compilación.
 */
@DisplayName("ProductServiceImpl - Tests de Integración con H2")
@SpringBootTest
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.url=jdbc:h2:mem:testdb"
})
class ProductServiceIntegrationTest {

    @Autowired
    private JpaProductRepository jpaProductRepository;

    @Autowired
    private ProductServiceImpl productService;

    @BeforeEach
    void clean() {
        jpaProductRepository.deleteAll();
    }

    private ProductEntity saveEntity(String name, String desc, BigDecimal price, int stock, boolean active) {
        ProductEntity e = new ProductEntity();
        e.setName(name); e.setDescription(desc); e.setPrice(price); e.setStock(stock); e.setActive(active);
        return jpaProductRepository.save(e);
    }

    @Nested
    @DisplayName("createProduct")
    class CreateProductIntegrationTest {

        @Test
        @DisplayName("Debería persistir un producto en la base de datos")
        void shouldPersistProductInDatabase() {
            // Arrange
            Product input = new Product(null, "Laptop Dell XPS", "Laptop de alta gama", BigDecimal.valueOf(1299.99), 5, true);

            // Act
            Product result = productService.createProduct(input);

            // Assert
            assertThat(result.getId()).isNotNull();
            ProductEntity saved = jpaProductRepository.findById(result.getId()).orElse(null);
            assertThat(saved).isNotNull();
            assertThat(saved.getName()).isEqualTo("Laptop Dell XPS");
            assertThat(saved.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(1299.99));
        }
    }

    @Nested
    @DisplayName("getAvailableProducts")
    class GetAvailableProductsIntegrationTest {

        @Test
        @DisplayName("Debería retornar solo productos disponibles de la BD")
        void shouldReturnOnlyAvailableProductsFromDatabase() {
            // Arrange
            saveEntity("Laptop",   "d", BigDecimal.TEN, 5, true);
            saveEntity("Mouse",    "d", BigDecimal.TEN, 0, true);
            saveEntity("Keyboard", "d", BigDecimal.TEN, 3, false);
            saveEntity("Monitor",  "d", BigDecimal.TEN, 2, true);

            // Act
            List<Product> result = productService.getAvailableProducts();

            // Assert
            assertThat(result).hasSize(2)
                    .extracting(Product::getName)
                    .containsExactlyInAnyOrder("Laptop", "Monitor");
        }
    }

    @Nested
    @DisplayName("searchProducts")
    class SearchProductsIntegrationTest {

        @Test
        @DisplayName("Debería buscar productos en la BD por nombre")
        void shouldSearchProductsInDatabase() {
            // Arrange
            saveEntity("Laptop Dell", "d", BigDecimal.TEN, 5, true);
            saveEntity("Laptop HP",   "d", BigDecimal.TEN, 3, true);
            saveEntity("Mouse",       "d", BigDecimal.TEN, 10, true);

            // Act
            List<Product> result = productService.searchProducts("Laptop");

            // Assert
            assertThat(result).hasSize(2)
                    .extracting(Product::getName)
                    .containsExactlyInAnyOrder("Laptop Dell", "Laptop HP");
        }

        @Test
        @DisplayName("Debería ser case-insensitive en búsquedas")
        void shouldSearchBeCaseInsensitive() {
            // Arrange
            saveEntity("Laptop Premium", "d", BigDecimal.TEN, 5, true);
            // Act
            List<Product> result = productService.searchProducts("laptop");
            // Assert
            assertThat(result).hasSize(1).extracting(Product::getName).contains("Laptop Premium");
        }
    }

    @Nested
    @DisplayName("updateProduct")
    class UpdateProductIntegrationTest {

        @Test
        @DisplayName("Debería actualizar un producto en la BD")
        void shouldUpdateProductInDatabase() {
            // Arrange
            ProductEntity saved = saveEntity("Old Name", "Old desc", BigDecimal.valueOf(100), 5, true);
            Product updateData = new Product(null, "New Name", "New desc", BigDecimal.valueOf(200), 10, true);

            // Act
            Product result = productService.updateProduct(saved.getId(), updateData);

            // Assert
            assertThat(result.getName()).isEqualTo("New Name");
            assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(200));
        }
    }

    @Nested
    @DisplayName("deleteProduct")
    class DeleteProductIntegrationTest {

        @Test
        @DisplayName("Debería eliminar un producto de la BD")
        void shouldDeleteProductFromDatabase() {
            // Arrange
            ProductEntity saved = saveEntity("To delete", "d", BigDecimal.TEN, 5, true);

            // Act
            productService.deleteProduct(saved.getId());

            // Assert
            assertThat(jpaProductRepository.findById(saved.getId())).isEmpty();
        }
    }
}

