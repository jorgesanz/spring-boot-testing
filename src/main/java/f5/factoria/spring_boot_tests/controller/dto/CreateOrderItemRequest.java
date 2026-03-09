package f5.factoria.spring_boot_tests.controller.dto;

public record CreateOrderItemRequest(
    Long productId,
    Integer quantity
) {}

