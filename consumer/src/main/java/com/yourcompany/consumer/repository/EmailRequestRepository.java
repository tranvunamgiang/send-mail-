package com.yourcompany.consumer.repository;
import com.yourcompany.consumer.model.EmailRequest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EmailRequestRepository extends JpaRepository<EmailRequest, Long> {}