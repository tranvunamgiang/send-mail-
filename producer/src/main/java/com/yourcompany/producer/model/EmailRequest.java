package com.yourcompany.producer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List; // Import List

@Entity
@Table(name = "email_requests")
@Getter
@Setter
public class EmailRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String subject;
    private String body;
    private String status;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // --- THAY ĐỔI LỚN BẮT ĐẦU TỪ ĐÂY ---
    @ManyToMany(fetch = FetchType.EAGER) // Đổi sang ManyToMany
    @JoinTable(
            name = "email_request_products",  // Tên bảng trung gian đã tạo
            joinColumns = @JoinColumn(name = "request_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products; // Đổi sang List<Product>
    // --- HẾT THAY ĐỔI ---

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
    }
}