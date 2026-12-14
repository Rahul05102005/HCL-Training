package com.hcl.notification.service;

import com.hcl.notification.repository.NotificationTemplateRepository;
import com.hcl.notification.sender.NotificationSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationSender defaultSender;
    private final NotificationSender smsSender;
    private final NotificationTemplateRepository templates;

    @Autowired
    public NotificationService(NotificationSender defaultSender,
                               @Qualifier("smsNotificationSender") NotificationSender smsSender,
                               NotificationTemplateRepository templates) {
        this.defaultSender = defaultSender;
        this.smsSender = smsSender;
        this.templates = templates;
    }

    public void sendWelcome() {
        defaultSender.sendNotification(templates.welcomeMessage());
    }

    public void sendMatchReminder() {
        smsSender.sendNotification(templates.reminderMessage());
    }
}
