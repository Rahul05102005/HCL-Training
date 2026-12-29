package com.hcl.solidpatterns.factory;
public class EmailNotification implements Notification {
    @Override public String send(String message) { return "Email notification: " + message; }
}
