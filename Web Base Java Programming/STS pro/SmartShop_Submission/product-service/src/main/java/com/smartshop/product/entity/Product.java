package com.smartshop.product.entity;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
public class Product {

	private String id;
	private String name,category;
	private BigDecimal price;
	private Map<String,String> specifications;
	
	public Product() {
		super();
	}

	public Product(String id, String name, String category, BigDecimal price, Map<String, String> specifications) {
		super();
		this.id = id;
		this.name = name;
		this.category = category;
		this.price = price;
		this.specifications = specifications;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Map<String, String> getSpecifications() {
		return specifications;
	}

	public void setSpecifications(Map<String, String> specifications) {
		this.specifications = specifications;
	}
	
	
}
