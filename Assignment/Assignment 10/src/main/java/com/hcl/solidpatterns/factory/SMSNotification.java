package com.hcl.solidpatterns.factory;
public class SMSNotification implements Notification {
    @Override public String send(String message) { return "SMS notification: " + message; }
}
