package com.hcl.solidpatterns.dependencyinjection;
public class ReminderService {
    private final MessageSender sender;
    public ReminderService(MessageSender sender) { this.sender = sender; }
    public String remind(String message) { return sender.send(message); }
}
