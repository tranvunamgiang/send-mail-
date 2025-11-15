package com.yourcompany.producer.service;

import com.yourcompany.producer.config.RabbitMQConfig;
import com.yourcompany.producer.dto.EmailRequestDTO;
import com.yourcompany.producer.model.Customer;
import com.yourcompany.producer.model.EmailRequest;
import com.yourcompany.producer.model.Product; // Import Product
import com.yourcompany.producer.repository.CustomerRepository;
import com.yourcompany.producer.repository.EmailRequestRepository;
import com.yourcompany.producer.repository.ProductRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List; // Import List

@Service
public class EmailRequestService {

    @Autowired private EmailRequestRepository emailRequestRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private ProductRepository productRepo; // Cần repo này
    @Autowired private RabbitTemplate rabbitTemplate;

    @Transactional
    public void processEmailRequest(EmailRequestDTO dto) {

        // 1. Tìm Customer (như cũ)
        Customer customer = customerRepo.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + dto.getCustomerId()));

        // 2. Tìm DANH SÁCH sản phẩm từ List<Integer>
        List<Product> products = productRepo.findAllById(dto.getProductIds());

        if(products.isEmpty()) {
            throw new RuntimeException("Không tìm thấy sản phẩm nào từ IDs: " + dto.getProductIds());
        }

        // 3. Tạo Email Request
        EmailRequest newRequest = new EmailRequest();
        newRequest.setCustomer(customer);
        newRequest.setSubject(dto.getSubject());
        newRequest.setBody(dto.getBody());

        // 4. Gán DANH SÁCH sản phẩm vào request
        newRequest.setProducts(products);

        // 5. Lưu vào CSDL (JPA sẽ tự lưu vào 2 bảng: email_requests VÀ email_request_products)
        EmailRequest savedRequest = emailRequestRepo.save(newRequest);

        // 6. Đẩy ID vào RabbitMQ (như cũ)
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMAIL_QUEUE, savedRequest.getId());
        System.out.println("Published request ID " + savedRequest.getId() + " to RabbitMQ.");
    }
}