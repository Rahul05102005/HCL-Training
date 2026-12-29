package com.hcl.solidpatterns.strategy;
import java.math.BigDecimal;
public class PaymentService {
    private final PaymentStrategy strategy;
    public PaymentService(PaymentStrategy strategy) { this.strategy = strategy; }
    public String checkout(BigDecimal amount) { return strategy.pay(amount); }
}
