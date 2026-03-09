package f5.factoria.spring_boot_tests.dto;

import java.math.BigDecimal;

public record ProductDTO(
    Long id,
    String name,
    String description,
    BigDecimal price,
    Integer stock,
    Boolean active
) {}

