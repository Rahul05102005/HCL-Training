package com.hcl.solidpatterns.dependencyinjection;
public class SmsMessageSender implements MessageSender {
    @Override public String send(String message) { return "SMS: " + message; }
}
