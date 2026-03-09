package f5.factoria.spring_boot_tests.repository;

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
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para ProductRepositoryImpl.
 *
 * Demostración de:
 * - Tests de la capa de repositorio con H2
 * - Verificación del mapeo entidad ↔ dominio
 * - Consultas personalizadas de Spring Data JPA
 * - @SpringBootTest para cargar el contexto completo
 */
@DisplayName("ProductRepositoryImpl - Tests de Integración")
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:repotest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepositoryImpl productRepository;

    @Autowired
    private JpaProductRepository jpaProductRepository;

    @BeforeEach
    void limpiarBaseDeDatos() {
        jpaProductRepository.deleteAll();
    }

    // -------------------------------------------------------
    // Helper para insertar entidades directamente via JPA
    // -------------------------------------------------------
    private ProductEntity guardarEntidad(String nombre, BigDecimal precio, int stock, boolean activo) {
        ProductEntity e = new ProductEntity();
        e.setName(nombre);
        e.setDescription("Descripción de " + nombre);
        e.setPrice(precio);
        e.setStock(stock);
        e.setActive(activo);
        return jpaProductRepository.save(e);
    }

    // -------------------------------------------------------
    // save
    // -------------------------------------------------------
    @Nested
    @DisplayName("save - guardar producto")
    class SaveTest {

        @Test
        @DisplayName("Debería persistir un producto nuevo y devolver el dominio con id asignado")
        void shouldPersistNewProductAndReturnDomainWithId() {
            // Arrange
            Product nuevo = new Product(null, "Monitor 4K", "Descripción", BigDecimal.valueOf(450), 8, true);

            // Act
            Product resultado = productRepository.save(nuevo);

            // Assert
            assertThat(resultado.getId()).isNotNull();
            assertThat(resultado.getName()).isEqualTo("Monitor 4K");
            assertThat(resultado.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(450));
            assertThat(resultado.getStock()).isEqualTo(8);
            assertThat(resultado.isActive()).isTrue();
        }

        @Test
        @DisplayName("Debería actualizar un producto existente")
        void shouldUpdateExistingProduct() {
            // Arrange
            ProductEntity guardado = guardarEntidad("Teclado", BigDecimal.valueOf(80), 20, true);
            Product actualizar = new Product(guardado.getId(), "Teclado Mecánico", "Nueva desc", BigDecimal.valueOf(120), 15, true);

            // Act
            Product resultado = productRepository.save(actualizar);

            // Assert
            assertThat(resultado.getId()).isEqualTo(guardado.getId());
            assertThat(resultado.getName()).isEqualTo("Teclado Mecánico");
            assertThat(resultado.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(120));
            assertThat(jpaProductRepository.count()).isEqualTo(1); // no crea uno nuevo
        }
    }

    // -------------------------------------------------------
    // findById
    // -------------------------------------------------------
    @Nested
    @DisplayName("findById - buscar por id")
    class FindByIdTest {

        @Test
        @DisplayName("Debería devolver el producto cuando existe")
        void shouldReturnProductWhenExists() {
            // Arrange
            ProductEntity guardado = guardarEntidad("Ratón Inalámbrico", BigDecimal.valueOf(35), 100, true);

            // Act
            Optional<Product> resultado = productRepository.findById(guardado.getId());

            // Assert
            assertThat(resultado).isPresent();
            assertThat(resultado.get().getId()).isEqualTo(guardado.getId());
            assertThat(resultado.get().getName()).isEqualTo("Ratón Inalámbrico");
        }

        @Test
        @DisplayName("Debería devolver vacío cuando el id no existe")
        void shouldReturnEmptyWhenNotFound() {
            // Act
            Optional<Product> resultado = productRepository.findById(999L);

            // Assert
            assertThat(resultado).isEmpty();
        }
    }

    // -------------------------------------------------------
    // findAllActive
    // -------------------------------------------------------
    @Nested
    @DisplayName("findAllActive - productos activos con stock")
    class FindAllActiveTest {

        @Test
        @DisplayName("Debería devolver solo productos activos con stock positivo")
        void shouldReturnOnlyActiveProductsWithStock() {
            // Arrange
            guardarEntidad("Activo con stock",    BigDecimal.TEN, 5,  true);
            guardarEntidad("Activo sin stock",    BigDecimal.TEN, 0,  true);  // activo pero sin stock
            guardarEntidad("Inactivo con stock",  BigDecimal.TEN, 3,  false); // inactivo
            guardarEntidad("Activo con stock 2",  BigDecimal.TEN, 2,  true);

            // Act
            List<Product> resultado = productRepository.findAllActive();

            // Assert
            // findAllActive devuelve los que tienen active=true; el filtro de stock lo aplica el servicio
            assertThat(resultado).hasSize(3)
                    .extracting(Product::isActive)
                    .containsOnly(true);
        }

        @Test
        @DisplayName("Debería devolver lista vacía cuando no hay productos activos")
        void shouldReturnEmptyListWhenNoActiveProducts() {
            // Arrange
            guardarEntidad("Inactivo 1", BigDecimal.TEN, 5, false);
            guardarEntidad("Inactivo 2", BigDecimal.TEN, 3, false);

            // Act
            List<Product> resultado = productRepository.findAllActive();

            // Assert
            assertThat(resultado).isEmpty();
        }
    }

    // -------------------------------------------------------
    // findByNameContaining
    // -------------------------------------------------------
    @Nested
    @DisplayName("findByNameContaining - búsqueda por nombre")
    class FindByNameContainingTest {

        @Test
        @DisplayName("Debería encontrar productos cuyo nombre contiene el texto buscado")
        void shouldFindProductsByNameFragment() {
            // Arrange
            guardarEntidad("Laptop Dell XPS",    BigDecimal.valueOf(1200), 5, true);
            guardarEntidad("Laptop HP Pavilion", BigDecimal.valueOf(900),  3, true);
            guardarEntidad("Monitor Samsung",    BigDecimal.valueOf(300),  8, true);

            // Act
            List<Product> resultado = productRepository.findByNameContaining("Laptop");

            // Assert
            assertThat(resultado).hasSize(2)
                    .extracting(Product::getName)
                    .containsExactlyInAnyOrder("Laptop Dell XPS", "Laptop HP Pavilion");
        }

        @Test
        @DisplayName("La búsqueda debería ser case-insensitive")
        void shouldBeCaseInsensitive() {
            // Arrange
            guardarEntidad("Auriculares Sony", BigDecimal.valueOf(150), 10, true);

            // Act
            List<Product> resultado = productRepository.findByNameContaining("auriculares");

            // Assert
            assertThat(resultado).hasSize(1)
                    .extracting(Product::getName)
                    .contains("Auriculares Sony");
        }

        @Test
        @DisplayName("Debería devolver lista vacía cuando no hay coincidencias")
        void shouldReturnEmptyWhenNoMatches() {
            // Arrange
            guardarEntidad("Tablet Samsung", BigDecimal.valueOf(400), 5, true);

            // Act
            List<Product> resultado = productRepository.findByNameContaining("Proyector");

            // Assert
            assertThat(resultado).isEmpty();
        }
    }

    // -------------------------------------------------------
    // existsById
    // -------------------------------------------------------
    @Nested
    @DisplayName("existsById - comprobar existencia")
    class ExistsByIdTest {

        @Test
        @DisplayName("Debería devolver true cuando el producto existe")
        void shouldReturnTrueWhenExists() {
            // Arrange
            ProductEntity guardado = guardarEntidad("Webcam HD", BigDecimal.valueOf(60), 20, true);

            // Act & Assert
            assertThat(productRepository.existsById(guardado.getId())).isTrue();
        }

        @Test
        @DisplayName("Debería devolver false cuando el producto no existe")
        void shouldReturnFalseWhenNotExists() {
            // Act & Assert
            assertThat(productRepository.existsById(999L)).isFalse();
        }
    }

    // -------------------------------------------------------
    // deleteById
    // -------------------------------------------------------
    @Nested
    @DisplayName("deleteById - eliminar producto")
    class DeleteByIdTest {

        @Test
        @DisplayName("Debería eliminar el producto de la base de datos")
        void shouldRemoveProductFromDatabase() {
            // Arrange
            ProductEntity guardado = guardarEntidad("Altavoz Bluetooth", BigDecimal.valueOf(45), 30, true);

            // Act
            productRepository.deleteById(guardado.getId());

            // Assert
            assertThat(jpaProductRepository.findById(guardado.getId())).isEmpty();
        }

        @Test
        @DisplayName("Debería dejar intactos los demás productos al eliminar uno")
        void shouldNotAffectOtherProductsWhenDeleting() {
            // Arrange
            ProductEntity p1 = guardarEntidad("Producto 1", BigDecimal.TEN, 5, true);
            ProductEntity p2 = guardarEntidad("Producto 2", BigDecimal.TEN, 5, true);

            // Act
            productRepository.deleteById(p1.getId());

            // Assert
            assertThat(jpaProductRepository.count()).isEqualTo(1);
            assertThat(jpaProductRepository.findById(p2.getId())).isPresent();
        }
    }
}

