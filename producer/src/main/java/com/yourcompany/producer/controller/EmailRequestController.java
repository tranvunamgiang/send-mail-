package com.yourcompany.producer.controller;

import com.yourcompany.producer.dto.EmailRequestDTO;
import com.yourcompany.producer.service.EmailRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List; // Import List

@Controller
@RequestMapping("/api/v1")
public class EmailRequestController {

    @Autowired
    private EmailRequestService emailRequestService;

    /**
     * Endpoint này dành cho API (JSON), ví dụ: Postman.
     * (Cũng được nâng cấp để nhận List<Integer> productIds)
     */
    @PostMapping("/send-email")
    public ResponseEntity<String> createEmailRequestJSON(@RequestBody EmailRequestDTO requestDTO) {
        try {
            emailRequestService.processEmailRequest(requestDTO);
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body("Email request accepted and is being processed.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Endpoint này dành cho Web Form (HTML) từ trang dashboard.
     * Nó nhận DANH SÁCH khách hàng và DANH SÁCH sản phẩm.
     */
    @PostMapping("/send-email-form")
    public String createEmailRequestForm(
            @RequestParam(value = "customerIds", required = false) List<Integer> customerIds,
            @RequestParam(value = "productIds", required = false) List<Integer> productIds,
            @RequestParam("subject") String subject,
            @RequestParam("body") String body) {

        if (customerIds == null || customerIds.isEmpty() || productIds == null || productIds.isEmpty()) {
            System.out.println("Bỏ qua: Cần chọn ít nhất 1 khách hàng VÀ 1 sản phẩm.");
            return "redirect:/email-dashboard";
        }

        try {
            // Lặp qua khách hàng (Tạo 1 mail cho mỗi khách)
            for (Integer customerId : customerIds) {

                EmailRequestDTO dto = new EmailRequestDTO();
                dto.setCustomerId(customerId);
                dto.setSubject(subject);
                dto.setBody(body);

                // Gán TOÀN BỘ danh sách sản phẩm vào DTO
                dto.setProductIds(productIds);

                // Gọi service
                emailRequestService.processEmailRequest(dto);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/email-dashboard";
    }
}