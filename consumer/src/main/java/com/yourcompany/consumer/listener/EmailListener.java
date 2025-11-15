package com.yourcompany.consumer.listener;

import com.yourcompany.consumer.model.EmailRequest;
import com.yourcompany.consumer.repository.EmailRequestRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class EmailListener {

    public static final String EMAIL_QUEUE = "emailQueue";

    @Autowired private JavaMailSender mailSender;
    @Autowired private EmailRequestRepository emailRequestRepository;
    @Autowired private TemplateEngine templateEngine;

    @RabbitListener(queues = EMAIL_QUEUE)
    public void handleEmailRequest(Long emailRequestId) {
        System.out.println("Received request ID: " + emailRequestId);

        // 1. Lấy request (đã tự động EAGER load cả list products)
        Optional<EmailRequest> requestOpt = emailRequestRepository.findById(emailRequestId);

        if (requestOpt.isEmpty()) {
            System.err.println("Request ID not found in DB: " + emailRequestId);
            return;
        }

        EmailRequest request = requestOpt.get();

        if (!"PENDING".equals(request.getStatus())) {
            System.out.println("Request ID " + emailRequestId + " was already processed.");
            return;
        }

        try {
            // 3. Tạo Context
            final Context context = new Context();
            context.setVariable("customerName", request.getCustomer().getFullName());

            // 4. Xử lý body
            String emailBody = request.getBody();
            if (emailBody == null) emailBody = "";
            String emailBodyHtml = emailBody.replace("\n", "<br />");
            context.setVariable("emailBodyHtml", emailBodyHtml);

            // 5. THAY ĐỔI: Đẩy DANH SÁCH sản phẩm vào template
            context.setVariable("productsList", request.getProducts());

            // 6. Render HTML
            final String htmlContent = templateEngine.process("email-template", context);

            // 7. Cấu hình MimeMessage
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setTo(request.getCustomer().getEmail());
            helper.setSubject(request.getSubject());
            helper.setText(htmlContent, true);

            // 8. Gửi mail
            mailSender.send(mimeMessage);

            // 9. Cập nhật status
            request.setStatus("SENT");
            emailRequestRepository.save(request);
            System.out.println("HTML Email SENT (with " + request.getProducts().size() + " products) to: " + request.getCustomer().getEmail());

        } catch (MailException | MessagingException e) {
            e.printStackTrace();
            request.setStatus("FAILED");
            emailRequestRepository.save(request);
            System.err.println("Email FAILED to send for ID: " + emailRequestId);
        }
    }
}