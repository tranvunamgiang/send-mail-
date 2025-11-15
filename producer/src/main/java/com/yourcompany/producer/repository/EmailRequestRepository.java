package com.yourcompany.producer.repository;
import com.yourcompany.producer.model.EmailRequest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EmailRequestRepository extends JpaRepository<EmailRequest, Long> {}