package f5.factoria.spring_boot_tests.service.model;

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
@DisplayName("Product Domain - Tests Unitarios")
class ProductTest {

    // Helper: producto válido con stock dado
    private Product product(int stock) {
        return new Product(1L, "Laptop", "desc", BigDecimal.TEN, stock, true);
    }

    @Nested
    @DisplayName("isAvailable")
    class IsAvailableTest {

        @Test
        @DisplayName("Debería estar disponible cuando está activo y tiene stock")
        void shouldBeAvailableWhenActiveAndHasStock() {
            assertThat(product(5).isAvailable()).isTrue();
        }

        @Test
        @DisplayName("No debería estar disponible cuando está inactivo")
        void shouldNotBeAvailableWhenInactive() {
            Product p = new Product(1L, "Laptop", "desc", BigDecimal.TEN, 5, false);
            assertThat(p.isAvailable()).isFalse();
        }

        @Test
        @DisplayName("No debería estar disponible cuando no tiene stock")
        void shouldNotBeAvailableWhenOutOfStock() {
            assertThat(product(0).isAvailable()).isFalse();
        }
    }

    @Nested
    @DisplayName("decreaseStock")
    class DecreaseStockTest {

        @Test
        @DisplayName("Debería disminuir el stock correctamente")
        void shouldDecreaseStockCorrectly() {
            Product p = product(10);
            p.decreaseStock(3);
            assertThat(p.getStock()).isEqualTo(7);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es 0")
        void shouldFailWhenQuantityIsZero() {
            Product p = product(10);
            assertThatThrownBy(() -> p.decreaseStock(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
            assertThat(p.getStock()).isEqualTo(10);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es negativa")
        void shouldFailWhenQuantityIsNegative() {
            Product p = product(10);
            assertThatThrownBy(() -> p.decreaseStock(-5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
        }

        @Test
        @DisplayName("Debería fallar cuando no hay stock suficiente")
        void shouldFailWhenInsufficientStock() {
            Product p = product(5);
            assertThatThrownBy(() -> p.decreaseStock(10))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Stock insuficiente");
            assertThat(p.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("Debería permitir disminuir todo el stock")
        void shouldAllowDecreasingAllStock() {
            Product p = product(5);
            p.decreaseStock(5);
            assertThat(p.getStock()).isZero();
            assertThat(p.isAvailable()).isFalse();
        }
    }

    @Nested
    @DisplayName("increaseStock")
    class IncreaseStockTest {

        @Test
        @DisplayName("Debería aumentar el stock correctamente")
        void shouldIncreaseStockCorrectly() {
            Product p = product(5);
            p.increaseStock(3);
            assertThat(p.getStock()).isEqualTo(8);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es 0")
        void shouldFailWhenQuantityIsZero() {
            Product p = product(5);
            assertThatThrownBy(() -> p.increaseStock(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
            assertThat(p.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("Debería fallar cuando la cantidad es negativa")
        void shouldFailWhenQuantityIsNegative() {
            Product p = product(5);
            assertThatThrownBy(() -> p.increaseStock(-3))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor a 0");
        }
    }
}

