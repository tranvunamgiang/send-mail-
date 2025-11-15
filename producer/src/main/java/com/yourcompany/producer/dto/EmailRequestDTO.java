package com.yourcompany.producer.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List; // Import List

@Getter
@Setter
public class EmailRequestDTO {
    private Integer customerId;
    private String subject;
    private String body;

    // THAY ĐỔI: Chuyển từ 1 sang List
    private List<Integer> productIds;
}