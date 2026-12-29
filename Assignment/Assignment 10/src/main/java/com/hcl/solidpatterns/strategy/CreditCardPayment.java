package com.hcl.solidpatterns.strategy;
import java.math.BigDecimal;
public class CreditCardPayment implements PaymentStrategy {
    @Override public String pay(BigDecimal amount) { return "Demo credit card payment of INR " + amount; }
}
