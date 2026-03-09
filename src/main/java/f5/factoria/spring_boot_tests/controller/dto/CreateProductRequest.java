package f5.factoria.spring_boot_tests.controller.dto;

import java.math.BigDecimal;

public record CreateProductRequest(
    String name,
    String description,
    BigDecimal price,
    Integer stock
) {}

