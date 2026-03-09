package f5.factoria.spring_boot_tests.dto;

public record CreateOrderItemRequest(
    Long productId,
    Integer quantity
) {}

