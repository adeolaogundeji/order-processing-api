package com.adeola.orderprocessingapi.order.dto;

import com.adeola.orderprocessingapi.order.Order;
import com.adeola.orderprocessingapi.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
		Long id,
		String customerName,
		String productName,
		Integer quantity,
		BigDecimal price,
		OrderStatus status,
		Instant createdAt,
		Instant updatedAt
) {
	public static OrderResponse from(Order order) {
		return new OrderResponse(
				order.getId(),
				order.getCustomerName(),
				order.getProductName(),
				order.getQuantity(),
				order.getPrice(),
				order.getStatus(),
				order.getCreatedAt(),
				order.getUpdatedAt()
		);
	}
}
