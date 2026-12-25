package com.smartshop.payment.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.smartshop.payment.entity.Payment;
import com.smartshop.payment.repository.PaymentRepository;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentRepository repo;

	public PaymentController(PaymentRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public List<Payment> all() {
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public Payment get(@PathVariable Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
	}

	@GetMapping("/customer/{customerId}")
	public List<Payment> byCustomer(@PathVariable Long customerId) {
		return repo.findByCustomerId(customerId);
	}

	@PostMapping
	public Payment create(@RequestBody Payment payment) {
		payment.setStatus("SUCCESS");
		payment.setCreatedAt(LocalDateTime.now());
		return repo.save(payment);
	}
}