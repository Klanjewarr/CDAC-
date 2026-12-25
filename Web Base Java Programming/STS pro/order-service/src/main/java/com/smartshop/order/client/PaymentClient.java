package com.smartshop.order.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service")
public interface PaymentClient {

	@PostMapping("/api/payments")
	Object createPayment(@RequestBody Map<String, Object> payment);
}