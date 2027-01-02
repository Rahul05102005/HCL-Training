package com.hcl.day41;

public class OrderService {
    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }

    public Order placeOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }

        try {
            Order savedOrder = orderRepository.save(order);
            notificationSender.sendOrderConfirmation(savedOrder);
            return savedOrder;
        } catch (RuntimeException exception) {
            throw new OrderProcessingException("Unable to save order " + order.id(), exception);
        }
    }

    public static class OrderProcessingException extends RuntimeException {
        public OrderProcessingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
