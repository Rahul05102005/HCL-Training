package com.hcl.notification;

import com.hcl.notification.demo.BeanScopeDemo;
import com.hcl.notification.lifecycle.LifecycleBean;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class NotificationApplication {
    public static void main(String[] args) {
        try (var context = new SpringApplicationBuilder(NotificationApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .run(args)) {
            System.out.println("Notification Lab context started.");

            var formatter = context.getBean("notificationDateFormatter", DateTimeFormatter.class);
            System.out.println("Configured date formatter: " + formatter.format(LocalDate.of(2026, 12, 14)));

            context.getBean(LifecycleBean.class).sendDemoNotifications();
            BeanScopeDemo.show(context);
        }
    }
}
