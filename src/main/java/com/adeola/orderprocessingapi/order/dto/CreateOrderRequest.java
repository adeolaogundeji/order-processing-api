package com.adeola.orderprocessingapi.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateOrderRequest(
		@NotBlank(message = "Customer name is required")
		@Size(max = 100, message = "Customer name must be 100 characters or fewer")
		String customerName,

		@NotBlank(message = "Product name is required")
		@Size(max = 100, message = "Product name must be 100 characters or fewer")
		String productName,

		@NotNull(message = "Quantity is required")
		@Min(value = 1, message = "Quantity must be at least 1")
		@Max(value = 10000, message = "Quantity must be 10,000 or fewer")
		Integer quantity,

		@NotNull(message = "Price is required")
		@DecimalMin(value = "0.01", message = "Price must be greater than 0")
		@Digits(integer = 8, fraction = 2, message = "Price must have up to 8 digits and 2 decimal places")
		BigDecimal price
) {
}
