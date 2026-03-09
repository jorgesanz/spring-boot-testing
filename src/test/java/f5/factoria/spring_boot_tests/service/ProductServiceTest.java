package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.repository.ProductRepository;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ProductServiceImpl.
 *
 * Demostración de:
 * - Uso de @Mock y @InjectMocks
 * - Mockito verify y cuando
 * - AssertJ para assertions
 * - Tests de casos normales y corner cases
 * - Nested test classes para organización
 */
@DisplayName("ProductServiceImpl - Tests Unitarios")
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product savedProduct() {
        return new Product(1L, "Laptop", "Laptop de alto rendimiento", BigDecimal.valueOf(999.99), 10, true);
    }

    @Nested
    @DisplayName("createProduct")
    class CreateProductTest {

        @Test
        @DisplayName("Debería crear un producto exitosamente con datos válidos")
        void shouldCreateProductWithValidData() {
            // Arrange
            Product input = new Product(null, "Laptop", "Laptop de alto rendimiento", BigDecimal.valueOf(999.99), 10, true);
            when(productRepository.save(any())).thenReturn(savedProduct());

            // Act
            Product result = productService.createProduct(input);

            // Assert
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Laptop");
            assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(999.99));
            assertThat(result.isActive()).isTrue();
            verify(productRepository, times(1)).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el nombre está vacío")
        void shouldFailWhenNameIsEmpty() {
            // Arrange
            Product input = new Product(null, "", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(input))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El nombre del producto no puede estar vacío");
            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el precio es negativo")
        void shouldFailWhenPriceIsNegative() {
            // Arrange
            Product input = new Product(null, "Prod", "desc", BigDecimal.valueOf(-10), 5, true);

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(input))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El precio debe ser mayor a 0");
            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el stock es negativo")
        void shouldFailWhenStockIsNegative() {
            // Arrange
            Product input = new Product(null, "Prod", "desc", BigDecimal.TEN, -5, true);

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(input))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El stock no puede ser negativo");
            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando la descripción es nula")
        void shouldFailWhenDescriptionIsNull() {
            // Arrange
            Product input = new Product(null, "Prod", null, BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(input))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La descripción del producto no puede estar vacía");
            verify(productRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getProduct")
    class GetProductTest {

        @Test
        @DisplayName("Debería obtener un producto por ID correctamente")
        void shouldGetProductById() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(savedProduct()));

            // Act
            Product result = productService.getProduct(1L);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Laptop");
            verify(productRepository).findById(1L);
        }

        @Test
        @DisplayName("Debería lanzar excepción cuando el producto no existe")
        void shouldThrowExceptionWhenProductNotFound() {
            // Arrange
            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> productService.getProduct(999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Producto no encontrado con id: 999");
        }
    }

    @Nested
    @DisplayName("getAvailableProducts")
    class GetAvailableProductsTest {

        @Test
        @DisplayName("Debería retornar solo productos disponibles")
        void shouldReturnOnlyAvailableProducts() {
            // Arrange
            Product p1 = new Product(1L, "Laptop", "d", BigDecimal.TEN, 5, true);
            Product p2 = new Product(2L, "Phone",  "d", BigDecimal.TEN, 0, true);  // sin stock
            Product p3 = new Product(3L, "Tablet", "d", BigDecimal.TEN, 3, false); // inactivo
            when(productRepository.findAllActive()).thenReturn(List.of(p1, p2, p3));

            // Act
            List<Product> result = productService.getAvailableProducts();

            // Assert
            assertThat(result).hasSize(1).extracting(Product::getId).containsExactly(1L);
        }

        @Test
        @DisplayName("Debería retornar lista vacía cuando no hay productos disponibles")
        void shouldReturnEmptyListWhenNoAvailableProducts() {
            // Arrange
            when(productRepository.findAllActive()).thenReturn(List.of());

            // Act & Assert
            assertThat(productService.getAvailableProducts()).isEmpty();
        }
    }

    @Nested
    @DisplayName("searchProducts")
    class SearchProductsTest {

        @Test
        @DisplayName("Debería buscar productos por nombre")
        void shouldSearchProductsByName() {
            // Arrange
            Product printer = new Product(2L, "Laser Printer", "d", BigDecimal.TEN, 3, true);
            when(productRepository.findByNameContaining("Laser")).thenReturn(List.of(printer));

            // Act
            List<Product> result = productService.searchProducts("Laser");

            // Assert
            assertThat(result).hasSize(1).extracting(Product::getName).containsExactly("Laser Printer");
        }

        @Test
        @DisplayName("Debería fallar cuando la búsqueda está vacía")
        void shouldFailWhenSearchIsEmpty() {
            // Act & Assert
            assertThatThrownBy(() -> productService.searchProducts(""))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El término de búsqueda no puede estar vacío");
            verify(productRepository, never()).findByNameContaining(anyString());
        }

        @Test
        @DisplayName("Debería fallar cuando la búsqueda es nula")
        void shouldFailWhenSearchIsNull() {
            // Act & Assert
            assertThatThrownBy(() -> productService.searchProducts(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El término de búsqueda no puede estar vacío");
        }
    }

    @Nested
    @DisplayName("deleteProduct")
    class DeleteProductTest {

        @Test
        @DisplayName("Debería eliminar un producto exitosamente")
        void shouldDeleteProduct() {
            // Arrange
            when(productRepository.existsById(1L)).thenReturn(true);

            // Act
            productService.deleteProduct(1L);

            // Assert
            verify(productRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Debería fallar cuando intenta eliminar un producto inexistente")
        void shouldFailWhenProductDoesNotExist() {
            // Arrange
            when(productRepository.existsById(999L)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> productService.deleteProduct(999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Producto no encontrado con id: 999");
            verify(productRepository, never()).deleteById(anyLong());
        }
    }
}
