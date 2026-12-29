package com.hcl.solidpatterns.factory;
public class NotificationFactory {
    public Notification create(String channel) {
        return switch (channel.trim().toLowerCase()) {
            case "email" -> new EmailNotification();
            case "sms" -> new SMSNotification();
            default -> throw new IllegalArgumentException("Unsupported notification channel: " + channel);
        };
    }
}
