package f5.factoria.spring_boot_tests.dto;

import java.math.BigDecimal;

public record OrderItemDTO(
    Long id,
    Long productId,
    String productName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal
) {}

