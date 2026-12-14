package com.hcl.notification.lifecycle;

import com.hcl.notification.service.NotificationService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class LifecycleBean {
    private final NotificationService notificationService;

    public LifecycleBean(NotificationService notificationService) {
        System.out.println("Lifecycle: constructor called.");
        this.notificationService = notificationService;
        System.out.println("Lifecycle: NotificationService received.");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("Lifecycle: @PostConstruct ran.");
    }

    public void sendDemoNotifications() {
        System.out.println("Lifecycle: bean in use.");
        notificationService.sendWelcome();
        notificationService.sendMatchReminder();
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Lifecycle: @PreDestroy ran.");
    }
}
