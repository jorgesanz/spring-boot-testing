package f5.factoria.spring_boot_tests.dto;

import java.math.BigDecimal;

public record CreateProductRequest(
    String name,
    String description,
    BigDecimal price,
    Integer stock
) {}

