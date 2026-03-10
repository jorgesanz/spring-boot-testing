package f5.factoria.spring_boot_tests.service;

import f5.factoria.spring_boot_tests.controller.dto.ProductResponse;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Cliente REST que consume una API externa de productos (ej: proveedor/catálogo externo).
 *
 * Demostración de:
 * - Componente que realiza llamadas HTTP a servicios externos
 * - Candidato perfecto para tests con @RestClientTest
 */
@Component
public class ProductRestClient {

    private final RestTemplate restTemplate;

    public ProductRestClient(RestTemplateBuilder builder) {
        this.restTemplate = builder
                .rootUri("https://api.external-catalog.com")
                .build();
    }

    /**
     * Obtiene un producto del catálogo externo por su ID.
     */
    public ProductResponse getProductFromExternalCatalog(Long id) {
        return restTemplate.getForObject("/api/products/{id}", ProductResponse.class, id);
    }

    /**
     * Obtiene todos los productos del catálogo externo.
     */
    public List<ProductResponse> getAllProductsFromExternalCatalog() {
        ProductResponse[] products = restTemplate.getForObject("/api/products", ProductResponse[].class);
        return products != null ? Arrays.asList(products) : List.of();
    }

    /**
     * Busca productos en el catálogo externo por query.
     */
    public List<ProductResponse> searchExternalProducts(String query) {
        ProductResponse[] products = restTemplate.getForObject(
                "/api/products/search?query={query}", ProductResponse[].class, query);
        return products != null ? Arrays.asList(products) : List.of();
    }
}

