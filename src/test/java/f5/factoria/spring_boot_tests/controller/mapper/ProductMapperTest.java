package f5.factoria.spring_boot_tests.controller.mapper;

import f5.factoria.spring_boot_tests.controller.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.controller.dto.ProductResponse;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para ProductMapper (MapStruct).
 *
 * Son tests puros sin Spring: MapStruct genera la implementación en compilación
 * y la obtenemos con Mappers.getMapper().
 *
 * Verificamos:
 * - CreateProductRequest → Product de dominio (id nulo, active=true por defecto)
 * - Product de dominio → ProductResponse (todos los campos)
 * - Lista de productos → lista de respuestas
 */
@DisplayName("ProductMapper - Tests Unitarios")
class ProductMapperTest {

    private ProductMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(ProductMapper.class);
    }

    // -------------------------------------------------------
    // toDomain — CreateProductRequest → Product
    // -------------------------------------------------------
    @Nested
    @DisplayName("toDomain(CreateProductRequest)")
    class ToDomainTest {

        @Test
        @DisplayName("Debería mapear todos los campos del request al dominio")
        void shouldMapAllFieldsFromRequest() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest(
                    "Laptop Dell", "Portátil de alta gama", BigDecimal.valueOf(1299.99), 5
            );

            // Act
            Product resultado = mapper.toDomain(request);

            // Assert
            assertThat(resultado.getName()).isEqualTo("Laptop Dell");
            assertThat(resultado.getDescription()).isEqualTo("Portátil de alta gama");
            assertThat(resultado.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(1299.99));
            assertThat(resultado.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("Debería asignar id nulo (el servidor lo genera)")
        void shouldSetIdToNull() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest("Mouse", "desc", BigDecimal.TEN, 10);

            // Act
            Product resultado = mapper.toDomain(request);

            // Assert
            assertThat(resultado.getId()).isNull();
        }

        @Test
        @DisplayName("Debería asignar active=true por defecto")
        void shouldSetActiveTrueByDefault() {
            // Arrange
            CreateProductRequest request = new CreateProductRequest("Teclado", "desc", BigDecimal.TEN, 20);

            // Act
            Product resultado = mapper.toDomain(request);

            // Assert
            assertThat(resultado.isActive()).isTrue();
        }
    }

    // -------------------------------------------------------
    // toResponse — Product → ProductResponse
    // -------------------------------------------------------
    @Nested
    @DisplayName("toResponse(Product)")
    class ToResponseTest {

        @Test
        @DisplayName("Debería mapear todos los campos del dominio a la respuesta")
        void shouldMapAllFieldsToResponse() {
            // Arrange
            Product product = new Product(42L, "Monitor 4K", "Alta resolución", BigDecimal.valueOf(399), 3, true);

            // Act
            ProductResponse resultado = mapper.toResponse(product);

            // Assert
            assertThat(resultado.id()).isEqualTo(42L);
            assertThat(resultado.name()).isEqualTo("Monitor 4K");
            assertThat(resultado.description()).isEqualTo("Alta resolución");
            assertThat(resultado.price()).isEqualByComparingTo(BigDecimal.valueOf(399));
            assertThat(resultado.stock()).isEqualTo(3);
            assertThat(resultado.active()).isTrue();
        }

        @Test
        @DisplayName("Debería mapear active=false correctamente")
        void shouldMapInactiveProduct() {
            // Arrange
            Product product = new Product(1L, "Producto descatalogado", "desc", BigDecimal.TEN, 0, false);

            // Act
            ProductResponse resultado = mapper.toResponse(product);

            // Assert
            assertThat(resultado.active()).isFalse();
            assertThat(resultado.stock()).isZero();
        }
    }

    // -------------------------------------------------------
    // toResponseList — List<Product> → List<ProductResponse>
    // -------------------------------------------------------
    @Nested
    @DisplayName("toResponseList(List<Product>)")
    class ToResponseListTest {

        @Test
        @DisplayName("Debería convertir una lista completa de productos")
        void shouldMapListOfProducts() {
            // Arrange
            List<Product> products = List.of(
                    new Product(1L, "Producto A", "desc", BigDecimal.valueOf(10), 5, true),
                    new Product(2L, "Producto B", "desc", BigDecimal.valueOf(20), 3, false)
            );

            // Act
            List<ProductResponse> resultado = mapper.toResponseList(products);

            // Assert
            assertThat(resultado).hasSize(2);
            assertThat(resultado.get(0).name()).isEqualTo("Producto A");
            assertThat(resultado.get(1).name()).isEqualTo("Producto B");
            assertThat(resultado.get(1).active()).isFalse();
        }

        @Test
        @DisplayName("Debería devolver lista vacía si la entrada está vacía")
        void shouldReturnEmptyListForEmptyInput() {
            // Act
            List<ProductResponse> resultado = mapper.toResponseList(List.of());

            // Assert
            assertThat(resultado).isEmpty();
        }
    }
}

