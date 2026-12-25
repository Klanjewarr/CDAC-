package com.smartshop.inventory.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.smartshop.inventory.entity.Stock;
import com.smartshop.inventory.repository.StockRepository;

@RestController
@RequestMapping("/api/inventory")
public class StockController {
	private final StockRepository repo; 
	
	public StockController(StockRepository r){
		repo = r;
	}
	
	@GetMapping
	public List<Stock> all() {
		return repo.findAll();
	}
	
	@GetMapping("/{pid}")
	public Stock get(@PathVariable String pid) {
		return repo.findAll().stream().filter(s->s.getProductId().equals(pid)).findFirst()
				.orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found"));
	}
	
	@PostMapping("/seed")
	public Stock seed(@RequestBody Map<String, Integer> b) {
		try {
			return get("P101");
		} catch (Exception e) {
			return repo.save(new Stock("P101", b.getOrDefault("quantity", 10),0));
		}
	}
	
	@PutMapping("/{pid}/reserve")
	public Stock reserve(@PathVariable String pid, @RequestParam (defaultValue = "1")int quantity) {
		Stock s = get(pid);
		if (quantity < 1 || s.getAvailableQuantity() < quantity)
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
		s.setAvailableQuantity(s.getAvailableQuantity() - quantity);
		s.setReservedQuantity(s.getReservedQuantity() + quantity);
		return repo.save(s);
	}
	
	@PutMapping("/{pid}/release")
	public Stock release(@PathVariable String pid, @RequestParam (defaultValue = "1")int quantity) {
		Stock s = get(pid);
		int n = Math.min(quantity, s.getReservedQuantity());
		s.setReservedQuantity(s.getReservedQuantity() - n);
		s.setAvailableQuantity(s.getAvailableQuantity() + n);
		return repo.save(s);
	}
	
	@PutMapping("/{pid}/commit")
	public Stock commit(@PathVariable String pid, @RequestParam (defaultValue = "1")int quantity) {
		Stock s = get(pid);
		s.setReservedQuantity(Math.max(0, s.getReservedQuantity() - quantity));
		return repo.save(s);
	}
}
