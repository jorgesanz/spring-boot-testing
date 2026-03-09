package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.dto.ProductDTO;
import f5.factoria.spring_boot_tests.entity.Product;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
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
 * Tests unitarios para ProductService.
 *
 * Demostración de:
 * - Uso de @Mock y @InjectMocks
 * - Mockito verify y cuando
 * - AssertJ para assertions
 * - Tests de casos normales y corner cases
 * - Nested test classes para organización
 */
@DisplayName("ProductService - Tests Unitarios")
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Nested
    @DisplayName("createProduct")
    class CreateProductTest {

        @Test
        @DisplayName("Debería crear un producto exitosamente con datos válidos")
        void shouldCreateProductWithValidData() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Laptop",
                    "Laptop de alto rendimiento",
                    BigDecimal.valueOf(999.99),
                    10
            );

            Product savedProduct = new Product();
            savedProduct.setId(1L);
            savedProduct.setName(request.name());
            savedProduct.setDescription(request.description());
            savedProduct.setPrice(request.price());
            savedProduct.setStock(request.stock());
            savedProduct.setActive(true);

            when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

            // Act
            ProductDTO result = productService.createProduct(request);

            // Assert
            assertThat(result)
                    .isNotNull()
                    .satisfies(product -> {
                        assertThat(product.id()).isEqualTo(1L);
                        assertThat(product.name()).isEqualTo("Laptop");
                        assertThat(product.price()).isEqualByComparingTo(BigDecimal.valueOf(999.99));
                        assertThat(product.stock()).isEqualTo(10);
                        assertThat(product.active()).isTrue();
                    });

            // Verificar que se llamó a save exactamente una vez
            verify(productRepository, times(1)).save(any(Product.class));
        }

        @Test
        @DisplayName("Debería fallar cuando el nombre está vacío")
        void shouldFailWhenNameIsEmpty() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "",
                    "Description",
                    BigDecimal.valueOf(10.0),
                    5
            );

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El nombre del producto no puede estar vacío");

            // Verificar que NO se llamó a save
            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el precio es negativo")
        void shouldFailWhenPriceIsNegative() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Product",
                    "Description",
                    BigDecimal.valueOf(-10.0),
                    5
            );

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El precio debe ser mayor a 0");

            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando el stock es negativo")
        void shouldFailWhenStockIsNegative() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Product",
                    "Description",
                    BigDecimal.valueOf(10.0),
                    -5
            );

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El stock no puede ser negativo");

            verify(productRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debería fallar cuando la descripción es nula")
        void shouldFailWhenDescriptionIsNull() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Product",
                    null,
                    BigDecimal.valueOf(10.0),
                    5
            );

            // Act & Assert
            assertThatThrownBy(() -> productService.createProduct(request))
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
            Product product = new Product();
            product.setId(1L);
            product.setName("Laptop");
            product.setPrice(BigDecimal.valueOf(999.99));

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            // Act
            ProductDTO result = productService.getProduct(1L);

            // Assert
            assertThat(result).isNotNull()
                    .extracting(ProductDTO::id, ProductDTO::name)
                    .containsExactly(1L, "Laptop");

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
            Product product1 = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);
            Product product2 = new Product(2L, "Phone", "desc", BigDecimal.TEN, 0, true); // Sin stock
            Product product3 = new Product(3L, "Tablet", "desc", BigDecimal.TEN, 3, false); // Inactivo

            when(productRepository.findByActive(true))
                    .thenReturn(List.of(product1, product2, product3));

            // Act
            List<ProductDTO> result = productService.getAvailableProducts();

            // Assert
            assertThat(result)
                    .hasSize(1)
                    .allMatch(p -> p.active() && p.stock() > 0)
                    .extracting(ProductDTO::id)
                    .containsExactly(1L);
        }

        @Test
        @DisplayName("Debería retornar lista vacía cuando no hay productos disponibles")
        void shouldReturnEmptyListWhenNoAvailableProducts() {
            // Arrange
            when(productRepository.findByActive(true)).thenReturn(List.of());

            // Act
            List<ProductDTO> result = productService.getAvailableProducts();

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("searchProducts")
    class SearchProductsTest {

        @Test
        @DisplayName("Debería buscar productos por nombre")
        void shouldSearchProductsByName() {
            // Arrange
            Product laptop = new Product(1L, "Laptop Dell", "desc", BigDecimal.TEN, 5, true);
            Product laserPrinter = new Product(2L, "Laser Printer", "desc", BigDecimal.TEN, 3, true);

            when(productRepository.findByNameContainingIgnoreCase("Laser"))
                    .thenReturn(List.of(laserPrinter));

            // Act
            List<ProductDTO> result = productService.searchProducts("Laser");

            // Assert
            assertThat(result)
                    .hasSize(1)
                    .extracting(ProductDTO::name)
                    .containsExactly("Laser Printer");
        }

        @Test
        @DisplayName("Debería fallar cuando la búsqueda está vacía")
        void shouldFailWhenSearchIsEmpty() {
            // Act & Assert
            assertThatThrownBy(() -> productService.searchProducts(""))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El término de búsqueda no puede estar vacío");

            verify(productRepository, never()).findByNameContainingIgnoreCase(anyString());
        }

        @Test
        @DisplayName("Debería fallar cuando la búsqueda es nula")
        void shouldFailWhenSearchIsNull() {
            // Act & Assert
            assertThatThrownBy(() -> productService.searchProducts(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("El término de búsqueda no puede estar vacío");
        }

        @Test
        @DisplayName("Debería retornar lista vacía cuando no hay coincidencias")
        void shouldReturnEmptyListWhenNoMatches() {
            // Arrange
            when(productRepository.findByNameContainingIgnoreCase("NonExistent"))
                    .thenReturn(List.of());

            // Act
            List<ProductDTO> result = productService.searchProducts("NonExistent");

            // Assert
            assertThat(result).isEmpty();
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

