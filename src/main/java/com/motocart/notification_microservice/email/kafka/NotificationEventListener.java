package com.motocart.notification_microservice.email.kafka;

import com.motocart.library.common.event.NotificationEvent;
import com.motocart.library.kafka.KafkaTopics;
import com.motocart.notification_microservice.email.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = KafkaTopics.NOTIFICATION_EVENTS, groupId = "notification-group")
    public void listen(NotificationEvent notificationEvent) {
        notificationService.sendEmail(notificationEvent);
    }
}
