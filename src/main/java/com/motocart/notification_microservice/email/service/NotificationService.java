package com.motocart.notification_microservice.email.service;

import com.motocart.library.common.event.NotificationEvent;
import java.util.Arrays;
import com.motocart.library.common.exception.GlobalException;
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

    public NotificationService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Retryable(retryFor = MailException.class, maxAttempts = 5, backoff = @Backoff(delay = 2000))
    public void sendEmail(NotificationEvent event) {
        NotificationMeta notificationMeta = NotificationMeta.from(event.getNotificationType());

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
            helper.setTo(event.getRecipientEmail());
            helper.setSubject(subject);
            helper.setText(html, true);
        } catch (MessagingException ex) {
            throw new GlobalException("Failed to set values to Mail");
        }

        mailSender.send(message);
    }
}
