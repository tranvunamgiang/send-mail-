package com.yourcompany.producer.controller;

import com.yourcompany.producer.repository.CustomerRepository;
import com.yourcompany.producer.repository.EmailRequestRepository;
import com.yourcompany.producer.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.Sort;

@Controller
public class EmailDashboardController {

    @Autowired
    private EmailRequestRepository emailRequestRepository;

    @Autowired
    private CustomerRepository customerRepository; // Cần cái này

    @Autowired
    private ProductRepository productRepository; // Cần cái này

    @GetMapping("/email-dashboard")
    public String showDashboard(Model model) {

        // 1. Dữ liệu cho BẢNG (Table)
        model.addAttribute("requests", emailRequestRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        ));

        // 2. Dữ liệu cho FORM (Dropdowns)
        model.addAttribute("allCustomers", customerRepository.findAll());
        model.addAttribute("allProducts", productRepository.findAll());

        return "email-dashboard";
    }
}