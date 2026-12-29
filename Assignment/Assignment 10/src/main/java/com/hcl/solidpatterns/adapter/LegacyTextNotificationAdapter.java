package com.hcl.solidpatterns.adapter;
import com.hcl.solidpatterns.factory.Notification;
public class LegacyTextNotificationAdapter implements Notification {
    private final LegacyTextGateway gateway;
    private final String destination;
    public LegacyTextNotificationAdapter(LegacyTextGateway gateway, String destination) { this.gateway = gateway; this.destination = destination; }
    @Override public String send(String message) { return gateway.dispatchText(destination, message); }
}
