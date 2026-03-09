package f5.factoria.spring_boot_tests.controller.mapper;

import f5.factoria.spring_boot_tests.controller.dto.ProductResponse;
import f5.factoria.spring_boot_tests.controller.dto.CreateProductRequest;
import f5.factoria.spring_boot_tests.service.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper de la capa controller: convierte entre DTOs HTTP y objetos de dominio Product.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /** CreateProductRequest → Product de dominio (sin id, activo por defecto) */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    Product toDomain(CreateProductRequest request);

    /** Product de dominio → ProductResponse */
    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(List<Product> products);
}

