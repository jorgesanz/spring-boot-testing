package f5.factoria.spring_boot_tests.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para la entidad Product.
 *
 * Demostración de:
 * - Tests de lógica de negocio en entidades
 * - Tests sin mocks (Pure Unit Tests)
 * - Validación de excepciones
 * - Corner cases en operaciones de stock
 */
@DisplayName("Product Entity - Tests Unitarios")
class ProductTest {

    @Nested
    @DisplayName("isAvailable")
    class IsAvailableTest {

        @Test
        @DisplayName("Debería estar disponible cuando está activo y tiene stock")
        void shouldBeAvailableWhenActiveAndHasStock() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThat(product.isAvailable()).isTrue();
        }

        @Test
        @DisplayName("No debería estar disponible cuando está inactivo")
        void shouldNotBeAvailableWhenInactive() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, false);

            // Act & Assert
            assertThat(product.isAvailable()).isFalse();
        }

        @Test
        @DisplayName("No debería estar disponible cuando no tiene stock")
        void shouldNotBeAvailableWhenOutOfStock() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 0, true);

            // Act & Assert
            assertThat(product.isAvailable()).isFalse();
        }
    }

    @Nested
    @DisplayName("decreaseStock")
    class DecreaseStockTest {

        @Test
        @DisplayName("Debería disminuir el stock correctamente")
        void shouldDecreaseStockCorrectly() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 10, true);

            // Act
            product.decreaseStock(3);

            // Assert
            assertThat(product.getStock()).isEqualTo(7);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es 0")
        void shouldFailWhenQuantityIsZero() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 10, true);

            // Act & Assert
            assertThatThrownBy(() -> product.decreaseStock(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");

            assertThat(product.getStock()).isEqualTo(10);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es negativa")
        void shouldFailWhenQuantityIsNegative() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 10, true);

            // Act & Assert
            assertThatThrownBy(() -> product.decreaseStock(-5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
        }

        @Test
        @DisplayName("Debería fallar cuando no hay stock suficiente")
        void shouldFailWhenInsufficientStock() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThatThrownBy(() -> product.decreaseStock(10))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Stock insuficiente");

            assertThat(product.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("Debería permitir disminuir todo el stock")
        void shouldAllowDecreasingAllStock() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act
            product.decreaseStock(5);

            // Assert
            assertThat(product.getStock()).isZero();
            assertThat(product.isAvailable()).isFalse();
        }
    }

    @Nested
    @DisplayName("increaseStock")
    class IncreaseStockTest {

        @Test
        @DisplayName("Debería aumentar el stock correctamente")
        void shouldIncreaseStockCorrectly() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act
            product.increaseStock(3);

            // Assert
            assertThat(product.getStock()).isEqualTo(8);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es 0")
        void shouldFailWhenQuantityIsZero() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThatThrownBy(() -> product.increaseStock(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");

            assertThat(product.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es negativa")
        void shouldFailWhenQuantityIsNegative() {
            // Arrange
            Product product = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, true);

            // Act & Assert
            assertThatThrownBy(() -> product.increaseStock(-3))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
        }
    }
}

