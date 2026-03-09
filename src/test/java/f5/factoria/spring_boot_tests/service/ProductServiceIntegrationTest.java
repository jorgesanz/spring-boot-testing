package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.dto.ProductDTO;
import f5.factoria.spring_boot_tests.entity.Product;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para ProductService con H2.
 *
 * Demostración de:
 * - @DataJpaTest para cargar solo la capa de persistencia
 * - H2 como base de datos en memoria
 * - Tests que interactúan con la base de datos real
 * - Validaciones end-to-end
 */
@DisplayName("ProductService - Tests de Integración con H2")
@DataJpaTest
@Import(ProductService.class)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.url=jdbc:h2:mem:testdb"
})
class ProductServiceIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @Nested
    @DisplayName("createProduct")
    class CreateProductIntegrationTest {

        @Test
        @DisplayName("Debería persistir un producto en la base de datos")
        void shouldPersistProductInDatabase() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Laptop Dell XPS",
                    "Laptop de alta gama para desarrollo",
                    BigDecimal.valueOf(1299.99),
                    5
            );

            // Act
            ProductDTO product = productService.createProduct(request);

            // Assert
            assertThat(product.id()).isNotNull();

            // Verificar que se guardó en la BD
            Product savedProduct = productRepository.findById(product.id()).orElse(null);
            assertThat(savedProduct)
                    .isNotNull()
                    .satisfies(p -> {
                        assertThat(p.getName()).isEqualTo("Laptop Dell XPS");
                        assertThat(p.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(1299.99));
                        assertThat(p.getStock()).isEqualTo(5);
                        assertThat(p.getActive()).isTrue();
                    });
        }
    }

    @Nested
    @DisplayName("getAvailableProducts")
    class GetAvailableProductsIntegrationTest {

        @Test
        @DisplayName("Debería retornar solo productos disponibles de la BD")
        void shouldReturnOnlyAvailableProductsFromDatabase() {
            // Arrange - Crear productos en la BD
            Product laptop = new Product(null, "Laptop", "desc", BigDecimal.TEN, 5, true);
            Product mouse = new Product(null, "Mouse", "desc", BigDecimal.TEN, 0, true); // Sin stock
            Product keyboard = new Product(null, "Keyboard", "desc", BigDecimal.TEN, 3, false); // Inactivo
            Product monitor = new Product(null, "Monitor", "desc", BigDecimal.TEN, 2, true);

            productRepository.saveAll(List.of(laptop, mouse, keyboard, monitor));

            // Act
            List<ProductDTO> result = productService.getAvailableProducts();

            // Assert
            assertThat(result)
                    .hasSize(2)
                    .extracting(ProductDTO::name)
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
            productRepository.saveAll(List.of(
                    new Product(null, "Laptop Dell", "desc", BigDecimal.TEN, 5, true),
                    new Product(null, "Laptop HP", "desc", BigDecimal.TEN, 3, true),
                    new Product(null, "Mouse Logitech", "desc", BigDecimal.TEN, 10, true),
                    new Product(null, "Keyboard Mechanical", "desc", BigDecimal.TEN, 7, true)
            ));

            // Act
            List<ProductDTO> result = productService.searchProducts("Laptop");

            // Assert
            assertThat(result)
                    .hasSize(2)
                    .extracting(ProductDTO::name)
                    .containsExactlyInAnyOrder("Laptop Dell", "Laptop HP");
        }

        @Test
        @DisplayName("Debería ser case-insensitive en búsquedas")
        void shouldSearchBeCaseInsensitive() {
            // Arrange
            productRepository.save(
                    new Product(null, "Laptop Premium", "desc", BigDecimal.TEN, 5, true)
            );

            // Act
            List<ProductDTO> result = productService.searchProducts("laptop");

            // Assert
            assertThat(result)
                    .hasSize(1)
                    .extracting(ProductDTO::name)
                    .contains("Laptop Premium");
        }
    }

    @Nested
    @DisplayName("updateProduct")
    class UpdateProductIntegrationTest {

        @Test
        @DisplayName("Debería actualizar un producto en la BD")
        void shouldUpdateProductInDatabase() {
            // Arrange
            Product product = productRepository.save(
                    new Product(null, "Old Name", "Old description",
                            BigDecimal.valueOf(100), 5, true)
            );

            CreateProductRequest updateRequest = new CreateProductRequest(
                    "New Name",
                    "New description",
                    BigDecimal.valueOf(200),
                    10
            );

            // Act
            ProductDTO result = productService.updateProduct(product.getId(), updateRequest);

            // Assert
            assertThat(result)
                    .satisfies(p -> {
                        assertThat(p.name()).isEqualTo("New Name");
                        assertThat(p.description()).isEqualTo("New description");
                        assertThat(p.price()).isEqualByComparingTo(BigDecimal.valueOf(200));
                        assertThat(p.stock()).isEqualTo(10);
                    });

            // Verificar en BD
            Product updated = productRepository.findById(product.getId()).orElseThrow();
            assertThat(updated.getName()).isEqualTo("New Name");
        }
    }

    @Nested
    @DisplayName("deleteProduct")
    class DeleteProductIntegrationTest {

        @Test
        @DisplayName("Debería eliminar un producto de la BD")
        void shouldDeleteProductFromDatabase() {
            // Arrange
            Product product = productRepository.save(
                    new Product(null, "Product to delete", "desc",
                            BigDecimal.TEN, 5, true)
            );
            Long productId = product.getId();

            // Act
            productService.deleteProduct(productId);

            // Assert
            assertThat(productRepository.findById(productId)).isEmpty();
        }
    }
}

