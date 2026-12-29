package com.hcl.solidpatterns.dependencyinjection;
public class EmailMessageSender implements MessageSender {
    @Override public String send(String message) { return "Email: " + message; }
}
