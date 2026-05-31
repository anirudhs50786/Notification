package com.motocart.notification_microservice.email.types;
import com.motocart.library.common.types.NotificationType;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum NotificationMeta {
    ORDER_COMPLETE(NotificationType.ORDER_COMPLETE, "email/order-complete", "Your Order is Confirmed!"),
    USER_REGISTRATION(NotificationType.USER_REGISTRATION,"email/user-registration", "Welcome to MotoCart!"),
    ADMIN_REGISTRATION(NotificationType.ADMIN_REGISTRATION, "email/admin-registration", "New Admin Registration"),
    INVENTORY_ALERT(NotificationType.INVENTORY_ALERT, "email/inventory-alert.html", "Low Inventory Alert"),
    PASSWORD_RESET(NotificationType.PASSWORD_RESET, "email/password-reset", "Password Reset Request");

    private final NotificationType notificationType;
    private final String template;
    private final String subject;

    NotificationMeta(NotificationType notificationType, String template, String subject) {
        this.template = template;
        this.subject = subject;
        this.notificationType = notificationType;
    }

    public static NotificationMeta from(NotificationType type) {
        return Arrays.stream(values())
                .filter(meta -> meta.notificationType == type)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported type: " + type));
    }
}

