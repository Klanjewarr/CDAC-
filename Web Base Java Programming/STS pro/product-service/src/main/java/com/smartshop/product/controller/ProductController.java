package com.smartshop.product.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.smartshop.product.entity.Product;
import com.smartshop.product.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	
	private final ProductRepository repo;
	
	public ProductController(ProductRepository r) {
		repo = r;
	}
	
	@GetMapping
	public List<Product> all() {
		return repo.findAll();
	}
	
	@GetMapping("/{id}")
	public Product one(@PathVariable String id) {
		return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not Found"));
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product create(@RequestBody Product p) {
		return repo.save(p);
	}
	
	@PutMapping("/{id}")
	public Product update(@PathVariable String id, @RequestBody  Product p) {
		Product old = one(id);
		old.setName(p.getName());
		old.setCategory(p.getCategory());
		old.setPrice(p.getPrice());
		old.setSpecifications(p.getSpecifications());
		return repo.save(old);
	}
	
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String id) {
		repo.delete(one(id));
	}
	
	@PostMapping("/seed")
	public List<Product> seed() {
		if(!repo.existsById("P101"))
			repo.save(new Product("P101", "Dell Laptop", "Electronics", new BigDecimal("65000"),
					Map.of("processor", "Intel i7", "ram", "16GB", "storage", "512GB SSD")));
		if(!repo.existsById("P102"))
			repo.save(new Product("P102", "Samasung Mobile", "Electronics", new BigDecimal("25000"),
					Map.of("ram", "8GB", "camera", "50MP", "battery", "5000mah")));
		return repo.findAll();
	}
}
