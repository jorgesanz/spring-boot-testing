package f5.factoria.spring_boot_tests.controller.dto;

import java.util.List;

public record CreateOrderRequest(
    String customerEmail,
    List<CreateOrderItemRequest> items
) {}

