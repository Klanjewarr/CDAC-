package com.smartshop.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartshop.inventory.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Long>{

}
