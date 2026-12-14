package com.hcl.notification.config;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AppConfig {
    @Bean
    public DateTimeFormatter notificationDateFormatter() {
        return DateTimeFormatter.ofPattern("dd MMM uuuu", Locale.ENGLISH);
    }
}
