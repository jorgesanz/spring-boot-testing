package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.dto.ProductDTO;
import f5.factoria.spring_boot_tests.entity.Product;
import f5.factoria.spring_boot_tests.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductDTO createProduct(CreateProductRequest request) {
        validateProductRequest(request);

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setActive(true);

        Product saved = productRepository.save(product);
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public ProductDTO getProduct(Long id) {
        return productRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProducts() {
        return productRepository.findByActive(true)
                .stream()
                .filter(Product::isAvailable)
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("El término de búsqueda no puede estar vacío");
        }
        return productRepository.findByNameContainingIgnoreCase(query)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public ProductDTO updateProduct(Long id, CreateProductRequest request) {
        validateProductRequest(request);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con id: " + id));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());

        Product updated = productRepository.save(product);
        return toDTO(updated);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Producto no encontrado con id: " + id);
        }
        productRepository.deleteById(id);
    }

    private void validateProductRequest(CreateProductRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
        if (request.description() == null || request.description().isBlank()) {
            throw new IllegalArgumentException("La descripción del producto no puede estar vacía");
        }
        if (request.price() == null || request.price().signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (request.stock() == null || request.stock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    private ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getActive()
        );
    }
}


