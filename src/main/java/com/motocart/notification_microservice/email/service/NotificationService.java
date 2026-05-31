package com.motocart.notification_microservice.email.service;

import com.motocart.library.common.event.NotificationEvent;
import java.util.Arrays;
import com.motocart.library.common.exception.GlobalException;
import com.motocart.library.security.user.service.UserService;
import com.motocart.notification_microservice.email.types.NotificationMeta;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class NotificationService {


    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final UserService userService;

    public NotificationService(JavaMailSender mailSender, TemplateEngine templateEngine, UserService userService) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.userService = userService;
    }

    @Retryable(retryFor = MailException.class, maxAttempts = 5, backoff = @Backoff(delay = 2000))
    public void sendEmail(NotificationEvent event) {
        NotificationMeta notificationMeta = NotificationMeta.from(event.getNotificationType());
        String recipientEmail = event.getRecipientEmail();
        String recipientName = event.getRecipientName();

        if (recipientEmail == null || recipientEmail.isEmpty()) {
            recipientEmail = userService.getUserById(event.getUserId()).getEmail();
            if (recipientEmail == null || recipientEmail.isEmpty()) {
                throw new GlobalException("Recipient email is not provided and cannot be retrieved for user ID: " + event.getUserId());
            }
        }

        if (recipientName == null) {
            recipientName = userService.getFormattedName(event.getUserId());
        }
        event.getPayload().putIfAbsent("recipientName", recipientName);
        String templateName = notificationMeta.getTemplate();
        if (Arrays.stream(NotificationMeta.values()).noneMatch(e -> e.getTemplate().equals(templateName))) {
            throw new GlobalException("Invalid email template: " + templateName);
        }

        Context context = new Context();
        context.setVariables(event.getPayload());

        String html = templateEngine.process(templateName, context);

        MimeMessage message = mailSender.createMimeMessage();
        String subject = event.getSubject() == null ? notificationMeta.getSubject() : event.getSubject();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(html, true);
        } catch (MessagingException ex) {
            throw new GlobalException("Failed to set values to Mail");
        }

        mailSender.send(message);
    }
}
