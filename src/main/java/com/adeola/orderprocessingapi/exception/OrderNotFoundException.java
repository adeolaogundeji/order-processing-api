package com.adeola.orderprocessingapi.exception;

public class OrderNotFoundException extends RuntimeException {

	public OrderNotFoundException(Long id) {
		super("Order with id " + id + " was not found");
	}
}
