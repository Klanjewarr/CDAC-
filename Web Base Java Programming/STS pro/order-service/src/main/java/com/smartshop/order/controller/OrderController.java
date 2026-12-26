package com.smartshop.order.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.smartshop.order.client.PaymentClient;
import com.smartshop.order.entity.Order;
import com.smartshop.order.repository.OrderRepository;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderRepository repo;
	private final RestTemplate restTemplate;
	private final PaymentClient paymentClient;

	public OrderController(OrderRepository repo, RestTemplate restTemplate, PaymentClient paymentClient) {
		this.repo = repo;
		this.restTemplate = restTemplate;
		this.paymentClient = paymentClient;
	}

	@GetMapping
	public List<Order> all() {
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public Order get(@PathVariable Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
	}

	@GetMapping("/customer/{customerId}")
	public List<Order> byCustomer(@PathVariable Long customerId) {
		return repo.findByCustomerId(customerId);
	}

	@PostMapping
	public Order create(@RequestBody Order order) {
		try {
			restTemplate.getForObject(
				"http://customer-service/api/customers/" + order.getCustomerId(),
				Object.class
			);
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + order.getCustomerId());
		}

		order.setStatus("PLACED");
		order.setCreatedAt(LocalDateTime.now());
		Order savedOrder = repo.save(order);

		paymentClient.createPayment(Map.of(
			"customerId", savedOrder.getCustomerId(),
			"productId", savedOrder.getProductId(),
			"amount", savedOrder.getTotalAmount()
		));

		return savedOrder;
	
		
	}
}