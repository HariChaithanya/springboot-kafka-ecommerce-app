package com.chaithu.stockservice.config;

import com.chaithu.stockservice.entity.Product;
import com.chaithu.stockservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.save(new Product("P001", "iPhone 15", 50, 999.99));
                productRepository.save(new Product("P002", "MacBook Pro", 25, 1999.99));
                productRepository.save(new Product("P003", "AirPods Pro", 100, 249.99));
            }
        };
    }
}
