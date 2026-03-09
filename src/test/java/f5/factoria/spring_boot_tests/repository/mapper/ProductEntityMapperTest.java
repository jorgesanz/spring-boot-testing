package f5.factoria.spring_boot_tests.repository.mapper;

import f5.factoria.spring_boot_tests.repository.entity.ProductEntity;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para ProductEntityMapper.
 *
 * Tests puros sin Spring: instanciamos el mapper directamente con new.
 *
 * Verificamos:
 * - ProductEntity → Product de dominio (toDomain)
 * - Product de dominio → ProductEntity (toEntity)
 * - Comportamiento con valores nulos
 */
@DisplayName("ProductEntityMapper - Tests Unitarios")
class ProductEntityMapperTest {

    private ProductEntityMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ProductEntityMapper();
    }

    // -------------------------------------------------------
    // toDomain — ProductEntity → Product
    // -------------------------------------------------------
    @Nested
    @DisplayName("toDomain(ProductEntity)")
    class ToDomainTest {

        @Test
        @DisplayName("Debería mapear todos los campos de la entidad al dominio")
        void shouldMapAllFieldsFromEntity() {
            // Arrange
            ProductEntity entity = new ProductEntity();
            entity.setId(1L);
            entity.setName("Laptop Dell");
            entity.setDescription("Portátil gaming");
            entity.setPrice(BigDecimal.valueOf(1299.99));
            entity.setStock(10);
            entity.setActive(true);

            // Act
            Product resultado = mapper.toDomain(entity);

            // Assert
            assertThat(resultado.getId()).isEqualTo(1L);
            assertThat(resultado.getName()).isEqualTo("Laptop Dell");
            assertThat(resultado.getDescription()).isEqualTo("Portátil gaming");
            assertThat(resultado.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(1299.99));
            assertThat(resultado.getStock()).isEqualTo(10);
            assertThat(resultado.isActive()).isTrue();
        }

        @Test
        @DisplayName("Debería mapear active=false correctamente")
        void shouldMapInactiveEntity() {
            // Arrange
            ProductEntity entity = new ProductEntity();
            entity.setId(2L);
            entity.setName("Producto descatalogado");
            entity.setDescription("desc");
            entity.setPrice(BigDecimal.TEN);
            entity.setStock(0);
            entity.setActive(false);

            // Act
            Product resultado = mapper.toDomain(entity);

            // Assert
            assertThat(resultado.isActive()).isFalse();
            assertThat(resultado.getStock()).isZero();
        }

        @Test
        @DisplayName("Debería devolver null cuando la entidad es null")
        void shouldReturnNullForNullEntity() {
            // Act & Assert
            assertThat(mapper.toDomain(null)).isNull();
        }
    }

    // -------------------------------------------------------
    // toEntity — Product → ProductEntity
    // -------------------------------------------------------
    @Nested
    @DisplayName("toEntity(Product)")
    class ToEntityTest {

        @Test
        @DisplayName("Debería mapear todos los campos del dominio a la entidad")
        void shouldMapAllFieldsFromDomain() {
            // Arrange
            Product product = new Product(5L, "Monitor 4K", "Alta resolución", BigDecimal.valueOf(399), 3, true);

            // Act
            ProductEntity resultado = mapper.toEntity(product);

            // Assert
            assertThat(resultado.getId()).isEqualTo(5L);
            assertThat(resultado.getName()).isEqualTo("Monitor 4K");
            assertThat(resultado.getDescription()).isEqualTo("Alta resolución");
            assertThat(resultado.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(399));
            assertThat(resultado.getStock()).isEqualTo(3);
            assertThat(resultado.getActive()).isTrue();
        }

        @Test
        @DisplayName("Debería mapear producto nuevo sin id (id=null)")
        void shouldMapNewProductWithNullId() {
            // Arrange
            Product product = new Product(null, "Webcam HD", "desc", BigDecimal.valueOf(60), 20, true);

            // Act
            ProductEntity resultado = mapper.toEntity(product);

            // Assert
            assertThat(resultado.getId()).isNull();
            assertThat(resultado.getName()).isEqualTo("Webcam HD");
        }

        @Test
        @DisplayName("Debería devolver null cuando el dominio es null")
        void shouldReturnNullForNullDomain() {
            // Act & Assert
            assertThat(mapper.toEntity(null)).isNull();
        }

        @Test
        @DisplayName("El mapeo toDomain(toEntity(product)) debería preservar todos los campos")
        void roundTripShouldPreserveAllFields() {
            // Arrange
            Product original = new Product(7L, "Teclado Mecánico", "RGB", BigDecimal.valueOf(120), 15, true);

            // Act
            Product resultado = mapper.toDomain(mapper.toEntity(original));

            // Assert
            assertThat(resultado.getId()).isEqualTo(original.getId());
            assertThat(resultado.getName()).isEqualTo(original.getName());
            assertThat(resultado.getDescription()).isEqualTo(original.getDescription());
            assertThat(resultado.getPrice()).isEqualByComparingTo(original.getPrice());
            assertThat(resultado.getStock()).isEqualTo(original.getStock());
            assertThat(resultado.isActive()).isEqualTo(original.isActive());
        }
    }
}

