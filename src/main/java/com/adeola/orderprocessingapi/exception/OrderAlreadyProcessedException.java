package com.adeola.orderprocessingapi.exception;

public class OrderAlreadyProcessedException extends RuntimeException {

	public OrderAlreadyProcessedException(Long id) {
		super("Order with id " + id + " has already been processed");
	}
}
