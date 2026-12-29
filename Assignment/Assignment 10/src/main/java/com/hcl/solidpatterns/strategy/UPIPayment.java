package com.hcl.solidpatterns.strategy;
import java.math.BigDecimal;
public class UPIPayment implements PaymentStrategy {
    @Override public String pay(BigDecimal amount) { return "Demo UPI payment of INR " + amount; }
}
