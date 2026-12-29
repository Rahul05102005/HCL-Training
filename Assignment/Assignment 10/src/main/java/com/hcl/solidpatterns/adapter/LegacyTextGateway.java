package com.hcl.solidpatterns.adapter;
/** Dummy legacy API with a different method shape from Notification. */
public class LegacyTextGateway {
    public String dispatchText(String destination, String body) { return "Legacy text to " + destination + ": " + body; }
}
