package f5.factoria.spring_boot_tests.repository;

import f5.factoria.spring_boot_tests.repository.mapper.ProductEntityMapper;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private final JpaProductRepository jpa;
    private final ProductEntityMapper mapper;

    public ProductRepositoryImpl(JpaProductRepository jpa, ProductEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        return mapper.toDomain(jpa.save(mapper.toEntity(product)));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findAllActive() {
        return jpa.findByActive(true).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Product> findByNameContaining(String name) {
        return jpa.findByNameContainingIgnoreCase(name).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}

