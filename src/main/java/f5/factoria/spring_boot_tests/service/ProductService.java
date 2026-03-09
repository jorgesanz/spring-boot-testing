package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.service.model.Product;

import java.util.List;

/**
 * Contrato del servicio de productos.
 * El controller depende de esta interfaz, no de la implementación.
 */
public interface ProductService {

    Product createProduct(Product product);

    Product getProduct(Long id);

    List<Product> getAvailableProducts();

    List<Product> searchProducts(String query);

    Product updateProduct(Long id, Product product);

    void deleteProduct(Long id);
}

