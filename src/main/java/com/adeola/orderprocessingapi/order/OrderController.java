package com.adeola.orderprocessingapi.order;

import com.adeola.orderprocessingapi.order.dto.CreateOrderRequest;
import com.adeola.orderprocessingapi.order.dto.OrderResponse;
import com.adeola.orderprocessingapi.order.dto.PageResponse;
import com.adeola.orderprocessingapi.order.dto.UpdateOrderRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
	}

	@GetMapping
	public PageResponse<OrderResponse> getAllOrders(
			@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
	) {
		return orderService.getAllOrders(pageable);
	}

	@GetMapping("/{id}")
	public OrderResponse getOrderById(@PathVariable @Positive(message = "Order id must be positive") Long id) {
		return orderService.getOrderById(id);
	}

	@PutMapping("/{id}")
	public OrderResponse updateOrder(
			@PathVariable @Positive(message = "Order id must be positive") Long id,
			@Valid @RequestBody UpdateOrderRequest request
	) {
		return orderService.updateOrder(id, request);
	}

	@PutMapping("/{id}/process")
	public OrderResponse processOrder(@PathVariable @Positive(message = "Order id must be positive") Long id) {
		return orderService.processOrder(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable @Positive(message = "Order id must be positive") Long id) {
		orderService.deleteOrder(id);
		return ResponseEntity.noContent().build();
	}
}
