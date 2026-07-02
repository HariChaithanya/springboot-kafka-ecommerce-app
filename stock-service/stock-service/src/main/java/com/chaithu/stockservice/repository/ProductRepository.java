package com.chaithu.stockservice.repository;

import com.chaithu.stockservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
