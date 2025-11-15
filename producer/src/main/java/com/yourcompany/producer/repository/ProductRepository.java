package com.yourcompany.producer.repository;
import com.yourcompany.producer.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product, Integer> {}