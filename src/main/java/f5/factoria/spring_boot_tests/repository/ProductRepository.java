package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.service.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de productos que usa el servicio.
 * La implementación vive en esta misma capa (repository).
 */
public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(Long id);

    List<Product> findAllActive();

    List<Product> findByNameContaining(String name);

    boolean existsById(Long id);

    void deleteById(Long id);
}

