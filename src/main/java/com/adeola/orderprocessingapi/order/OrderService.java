package com.adeola.orderprocessingapi.order;

import com.adeola.orderprocessingapi.exception.OrderAlreadyProcessedException;
import com.adeola.orderprocessingapi.exception.OrderNotFoundException;
import com.adeola.orderprocessingapi.order.dto.CreateOrderRequest;
import com.adeola.orderprocessingapi.order.dto.OrderResponse;
import com.adeola.orderprocessingapi.order.dto.PageResponse;
import com.adeola.orderprocessingapi.order.dto.UpdateOrderRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

	private final OrderRepository orderRepository;

	public OrderService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	public OrderResponse createOrder(CreateOrderRequest request) {
		Order order = new Order(
				request.customerName(),
				request.productName(),
				request.quantity(),
				request.price()
		);

		return OrderResponse.from(orderRepository.save(order));
	}

	@Transactional(readOnly = true)
	public PageResponse<OrderResponse> getAllOrders(Pageable pageable) {
		return PageResponse.from(orderRepository.findAll(pageable).map(OrderResponse::from));
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Long id) {
		return OrderResponse.from(findOrderById(id));
	}

	public OrderResponse updateOrder(Long id, UpdateOrderRequest request) {
		Order order = findOrderById(id);
		order.updateDetails(
				request.customerName(),
				request.productName(),
				request.quantity(),
				request.price()
		);

		return OrderResponse.from(orderRepository.save(order));
	}

	public OrderResponse processOrder(Long id) {
		Order order = findOrderById(id);

		if (order.getStatus() == OrderStatus.PROCESSED) {
			throw new OrderAlreadyProcessedException(id);
		}

		order.markProcessed();
		return OrderResponse.from(orderRepository.save(order));
	}

	public void deleteOrder(Long id) {
		Order order = findOrderById(id);
		orderRepository.delete(order);
	}

	private Order findOrderById(Long id) {
		return orderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException(id));
	}
}
