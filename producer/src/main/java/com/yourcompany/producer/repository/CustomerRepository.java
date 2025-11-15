package com.yourcompany.producer.repository;
import com.yourcompany.producer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<Customer, Integer> {}