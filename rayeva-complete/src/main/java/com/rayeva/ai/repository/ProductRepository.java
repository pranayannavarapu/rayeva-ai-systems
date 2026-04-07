package com.rayeva.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rayeva.ai.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
