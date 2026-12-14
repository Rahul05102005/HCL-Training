package com.hcl.notification.repository;

import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationTemplateRepository {
    private final Map<String, String> templates = Map.of(
            "welcome", "Welcome to the tournament.",
            "reminder", "Your match starts in 30 minutes.");

    public String welcomeMessage() {
        return templates.get("welcome");
    }

    public String reminderMessage() {
        return templates.get("reminder");
    }
}
